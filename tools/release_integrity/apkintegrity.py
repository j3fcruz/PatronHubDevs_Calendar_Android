"""PatronHubDevs release integrity helpers: APK SHA-256, signing certificate fingerprints, apksigner lookup.

Standard library only. Works on Windows, Linux and macOS.
"""
from __future__ import annotations

import hashlib
import os
import re
import shutil
import struct
import subprocess
import zipfile
from pathlib import Path

PUBLISHER = "PatronHubDevs IT Services"
SIG_BLOCK_MAGIC = b"APK Sig Block 42"
V2_BLOCK_ID = 0x7109871A
V3_BLOCK_ID = 0xF05368C0
V31_BLOCK_ID = 0x1B93AD61


class ApkError(Exception):
    """The file is not a usable APK."""


def sha256_file(path: str | os.PathLike) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def normalize_hex(value: str) -> str:
    """'AA:BB cc' -> 'aabbcc' (lowercase, no separators)."""
    return re.sub(r"[^0-9a-fA-F]", "", value or "").lower()


def is_sha256_hex(value: str) -> bool:
    return bool(re.fullmatch(r"[0-9a-f]{64}", value or ""))


def check_apk_file(path: str | os.PathLike) -> None:
    p = Path(path)
    if not p.is_file():
        raise ApkError(f"file not found: {p}")
    if not zipfile.is_zipfile(p):
        raise ApkError("not a ZIP/APK file")
    with zipfile.ZipFile(p) as z:
        if "AndroidManifest.xml" not in z.namelist():
            raise ApkError("no AndroidManifest.xml inside; not an APK")


# ---------------------------------------------------------------- APK Signing Block (v2/v3) parser
def _find_eocd(data: bytes) -> int:
    idx = data.rfind(b"PK\x05\x06", max(0, len(data) - 65_557))
    if idx < 0:
        raise ApkError("end of central directory not found")
    return idx


def _read_len_prefixed(buf: bytes, pos: int) -> tuple[bytes, int]:
    (n,) = struct.unpack_from("<I", buf, pos)
    return buf[pos + 4: pos + 4 + n], pos + 4 + n


def signing_block_certificates(path: str | os.PathLike) -> list[bytes]:
    """DER certificates of every signer found in a v2/v3/v3.1 APK Signing Block (empty list if there is none).

    This only READS the certificates. It does not validate the signature: use apksigner for that."""
    data = Path(path).read_bytes()
    eocd = _find_eocd(data)
    (cd_offset,) = struct.unpack_from("<I", data, eocd + 16)
    if cd_offset < 32 or data[cd_offset - 16: cd_offset] != SIG_BLOCK_MAGIC:
        return []
    (size2,) = struct.unpack_from("<Q", data, cd_offset - 24)
    start = cd_offset - size2 - 8
    if start < 0:
        raise ApkError("corrupt APK Signing Block")
    (size1,) = struct.unpack_from("<Q", data, start)
    if size1 != size2:
        raise ApkError("corrupt APK Signing Block (size mismatch)")
    pos, end = start + 8, cd_offset - 24
    certs: list[bytes] = []
    while pos < end:
        (pair_len,) = struct.unpack_from("<Q", data, pos)
        (pair_id,) = struct.unpack_from("<I", data, pos + 8)
        value = data[pos + 12: pos + 8 + pair_len]
        pos += 8 + pair_len
        if pair_id not in (V2_BLOCK_ID, V3_BLOCK_ID, V31_BLOCK_ID):
            continue
        signers, _ = _read_len_prefixed(value, 0)
        p = 0
        while p < len(signers):
            signer, p = _read_len_prefixed(signers, p)
            signed_data, _ = _read_len_prefixed(signer, 0)
            _digests, q = _read_len_prefixed(signed_data, 0)
            cert_seq, _ = _read_len_prefixed(signed_data, q)
            c = 0
            while c < len(cert_seq):
                cert, c = _read_len_prefixed(cert_seq, c)
                certs.append(cert)
                break  # first certificate = the signer's own; the rest is the lineage/chain
    return certs


# ---------------------------------------------------------------- v1 (JAR) fallback through keytool
def _find_tool(name: str) -> str | None:
    found = shutil.which(name)
    if found:
        return found
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        for cand in (Path(java_home) / "bin" / name, Path(java_home) / "bin" / f"{name}.exe"):
            if cand.is_file():
                return str(cand)
    return None


def v1_certificate_fingerprints(path: str | os.PathLike) -> list[str]:
    keytool = _find_tool("keytool")
    if not keytool:
        return []
    r = subprocess.run([keytool, "-printcert", "-jarfile", str(path)], capture_output=True, text=True)
    if r.returncode != 0:
        return []
    return [normalize_hex(m) for m in re.findall(r"SHA256:\s*([0-9A-Fa-f:]{95})", r.stdout)]


# ---------------------------------------------------------------- apksigner
def find_apksigner(explicit: str | None = None) -> str | None:
    if explicit:
        return explicit if Path(explicit).is_file() else None
    env = os.environ.get("APKSIGNER")
    if env and Path(env).is_file():
        return env
    found = shutil.which("apksigner") or shutil.which("apksigner.bat")
    if found:
        return found
    for var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        sdk = os.environ.get(var)
        if not sdk:
            continue
        for name in ("apksigner.bat", "apksigner"):
            hits = sorted(Path(sdk, "build-tools").glob(f"*/{name}"), reverse=True)
            if hits:
                return str(hits[0])
    return None


def apksigner_verify(apksigner: str, apk: str | os.PathLike) -> tuple[bool, list[str], str]:
    """(signature valid, signer certificate SHA-256 list, raw output) using the Android SDK's apksigner."""
    r = subprocess.run([apksigner, "verify", "--print-certs", str(apk)], capture_output=True, text=True)
    out = (r.stdout or "") + (r.stderr or "")
    certs = [normalize_hex(m) for m in re.findall(r"certificate SHA-256 digest:\s*([0-9A-Fa-f]{64})", out)]
    return r.returncode == 0, certs, out


# ---------------------------------------------------------------- unified lookup
def signing_certificate_sha256(path: str | os.PathLike, apksigner: str | None = None) -> tuple[list[str], str]:
    """(fingerprints, method). method is 'apksigner', 'apk-signing-block' or 'jar-signature (keytool)'; [] when unsigned."""
    signer = find_apksigner(apksigner)
    if signer:
        ok, certs, _ = apksigner_verify(signer, path)
        if certs:
            return certs, "apksigner"
    block = [hashlib.sha256(c).hexdigest() for c in signing_block_certificates(path)]
    if block:
        return block, "apk-signing-block"
    v1 = v1_certificate_fingerprints(path)
    if v1:
        return v1, "jar-signature (keytool)"
    return [], "none"
