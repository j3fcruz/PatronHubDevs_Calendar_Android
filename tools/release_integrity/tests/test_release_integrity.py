"""Tests for the release integrity tools.

Real tools: keytool/jarsigner create genuine v1 (JAR) signatures with two different certificates.
Synthetic: a hand-built APK Signing Block (v2 layout) checks the block parser, because apksigner is not available
in every environment. Cryptographic validation by apksigner is NOT covered here.
"""
import hashlib
import json
import shutil
import struct
import subprocess
import sys
import zipfile
from pathlib import Path

import pytest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import apkintegrity as ai  # noqa: E402
import make_manifest as mm  # noqa: E402
import verify_apk as va  # noqa: E402

@pytest.fixture(autouse=True)
def no_apksigner(monkeypatch):
    """Keep the tests hermetic: never pick up a real apksigner (it would reject these synthetic APKs)."""
    monkeypatch.setattr(ai, "find_apksigner", lambda explicit=None: None)


HAVE_JDK = bool(shutil.which("keytool") and shutil.which("jarsigner"))
needs_jdk = pytest.mark.skipif(not HAVE_JDK, reason="keytool/jarsigner not available")


def make_unsigned_apk(path: Path, payload: bytes = b"hello") -> Path:
    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("AndroidManifest.xml", b"\x03\x00\x08\x00manifest")
        z.writestr("classes.dex", b"dex\n" + payload)
    return path


def make_keystore(path: Path, alias: str, cn: str) -> None:
    subprocess.run(
        ["keytool", "-genkeypair", "-keystore", str(path), "-storepass", "testpass", "-keypass", "testpass",
         "-alias", alias, "-keyalg", "RSA", "-keysize", "2048", "-validity", "30", "-dname", f"CN={cn}"],
        check=True, capture_output=True)


def jar_sign(apk: Path, keystore: Path, alias: str) -> Path:
    subprocess.run(["jarsigner", "-keystore", str(keystore), "-storepass", "testpass", "-keypass", "testpass",
                    str(apk), alias], check=True, capture_output=True)
    return apk


def cert_fp_from_keystore(keystore: Path, alias: str) -> str:
    out = subprocess.run(["keytool", "-list", "-keystore", str(keystore), "-storepass", "testpass", "-alias", alias],
                         check=True, capture_output=True, text=True).stdout
    import re
    return ai.normalize_hex(re.search(r"SHA-?256[^:]*:\s*([0-9A-Fa-f:]{95})", out).group(1))


def with_v2_block(src: Path, dst: Path, cert: bytes) -> None:
    """Copy a zip and insert a synthetic APK Signing Block (v2 layout) carrying `cert` before the central directory."""
    data = src.read_bytes()
    eocd = data.rfind(b"PK\x05\x06")
    (cd_offset,) = struct.unpack_from("<I", data, eocd + 16)

    def lp(b: bytes) -> bytes:
        return struct.pack("<I", len(b)) + b

    signed_data = lp(lp(b"")) + lp(lp(cert)) + lp(b"")          # digests, certificates, attributes
    signer = lp(signed_data) + lp(b"") + lp(b"")                   # signed data, signatures, public key
    value = lp(lp(signer))                                         # signers sequence
    pair = struct.pack("<Q", len(value) + 4) + struct.pack("<I", ai.V2_BLOCK_ID) + value
    size = len(pair) + 8 + 16
    block = struct.pack("<Q", size) + pair + struct.pack("<Q", size) + ai.SIG_BLOCK_MAGIC
    out = bytearray(data[:cd_offset] + block + data[cd_offset:])
    new_eocd = eocd + len(block)
    struct.pack_into("<I", out, new_eocd + 16, cd_offset + len(block))
    dst.write_bytes(bytes(out))


# ------------------------------------------------------------------ helpers
def test_sha256_file_and_hex_helpers(tmp_path):
    f = tmp_path / "x.bin"
    f.write_bytes(b"abc")
    assert ai.sha256_file(f) == hashlib.sha256(b"abc").hexdigest()
    assert ai.normalize_hex("AB:cd 01") == "abcd01"
    assert ai.is_sha256_hex("a" * 64) and not ai.is_sha256_hex("A" * 64) and not ai.is_sha256_hex("a" * 63)


def test_check_apk_file_rejects_non_apks(tmp_path):
    (tmp_path / "t.txt").write_text("nope")
    with pytest.raises(ai.ApkError):
        ai.check_apk_file(tmp_path / "t.txt")
    with pytest.raises(ai.ApkError):
        ai.check_apk_file(tmp_path / "missing.apk")
    z = tmp_path / "plain.zip"
    with zipfile.ZipFile(z, "w") as zf:
        zf.writestr("a.txt", "x")
    with pytest.raises(ai.ApkError):
        ai.check_apk_file(z)


# ------------------------------------------------------------------ signing block parser (synthetic)
def test_signing_block_parser_extracts_certificate(tmp_path):
    base = make_unsigned_apk(tmp_path / "a.apk")
    cert = b"\x30\x82fake-der-certificate-bytes"
    signed = tmp_path / "b.apk"
    with_v2_block(base, signed, cert)
    assert ai.signing_block_certificates(signed) == [cert]
    assert zipfile.ZipFile(signed).testzip() is None  # still a valid zip
    assert ai.signing_block_certificates(base) == []


# ------------------------------------------------------------------ real v1 signatures via the JDK
@needs_jdk
def test_manifest_and_verification_roundtrip_with_real_signatures(tmp_path, monkeypatch):
    ks = tmp_path / "pub.jks"
    make_keystore(ks, "pub", "PatronHubDevs Test")
    apk = jar_sign(make_unsigned_apk(tmp_path / "Calendar.apk"), ks, "pub")
    expected_fp = cert_fp_from_keystore(ks, "pub")

    m = mm.build_manifest(apk, app_name="Calendar", package="com.example.cal", version_name="1.0", version_code=1,
                          channel="release", timestamp="2026-11-26T08:00:00Z")
    assert m["apkSha256"] == hashlib.sha256(apk.read_bytes()).hexdigest()      # hash of the FINAL signed bytes
    assert m["signingCertificateSha256"] == expected_fp
    assert m["publisher"] == "PatronHubDevs IT Services" and m["releaseChannel"] == "release"

    rc = mm.main(["--apk", str(apk), "--out-dir", str(tmp_path / "out"), "--app-name", "Calendar", "--package", "com.example.cal",
                  "--version-name", "1.0", "--version-code", "1", "--build-timestamp", "2026-11-26T08:00:00Z"])
    assert rc == 0
    manifest = tmp_path / "out" / "Calendar.apk.manifest.json"
    assert json.loads(manifest.read_text())["apkSha256"] == m["apkSha256"]
    assert (tmp_path / "out" / "Calendar.apk.sha256").read_text() == f"{m['apkSha256']}  Calendar.apk\n"
    for secret in ("pass", "password", "token", "key"):
        assert secret not in manifest.read_text().lower().replace("signingcertificatesha256", "")

    # genuine APK: hash and certificate match. No apksigner here, so the status must say the signature was not validated.
    status, _ = va.verify(manifest, apk)
    assert status == va.HASH_OK_UNVALIDATED

    # deliberately modified APK -> hash mismatch
    tampered = tmp_path / "tampered.apk"
    tampered.write_bytes(apk.read_bytes() + b"\x00")
    assert va.verify(manifest, tampered)[0] == va.HASH_MISMATCH

    # APK signed with ANOTHER certificate but made to claim the same hash is impossible, so give the manifest of the
    # other APK its own hash: the certificate comparison must then fail.
    other_ks = tmp_path / "other.jks"
    make_keystore(other_ks, "evil", "Somebody Else")
    other = jar_sign(make_unsigned_apk(tmp_path / "Other.apk"), other_ks, "evil")
    forged = json.loads(manifest.read_text())
    forged["apkSha256"] = hashlib.sha256(other.read_bytes()).hexdigest()
    forged["apkFilename"] = other.name
    forged_path = tmp_path / "forged.json"
    forged_path.write_text(json.dumps(forged))
    assert va.verify(forged_path, other)[0] == va.SIG_MISMATCH

    # the publisher certificate can also be pinned from a separate trusted source
    assert va.verify(manifest, apk, expected_cert=expected_fp)[0] == va.HASH_OK_UNVALIDATED
    assert va.verify(manifest, apk, expected_cert="0" * 64)[0] == va.SIG_MISMATCH


def test_unsigned_apk_cannot_get_a_manifest(tmp_path):
    apk = make_unsigned_apk(tmp_path / "u.apk")
    with pytest.raises(ai.ApkError):
        mm.build_manifest(apk, app_name="C", package="p", version_name="1", version_code=1, channel="release", timestamp="t")


def test_verifier_statuses_for_bad_inputs(tmp_path):
    apk = make_unsigned_apk(tmp_path / "a.apk")
    assert va.verify(tmp_path / "none.json", apk)[0] == va.NO_MANIFEST
    bad = tmp_path / "bad.json"
    bad.write_text("{not json")
    assert va.verify(bad, apk)[0] == va.NO_MANIFEST
    partial = tmp_path / "partial.json"
    partial.write_text(json.dumps({"publisher": "x"}))
    assert va.verify(partial, apk)[0] == va.NO_MANIFEST
    good = {k: "x" for k in va.REQUIRED}
    good.update(apkSha256="a" * 64, signingCertificateSha256="b" * 64, versionCode=1)
    gp = tmp_path / "good.json"
    gp.write_text(json.dumps(good))
    junk = tmp_path / "junk.apk"
    junk.write_text("not an apk")
    assert va.verify(gp, junk)[0] == va.BAD_APK
    assert va.verify(gp, apk)[0] == va.HASH_MISMATCH


def test_synthetic_signing_block_certificate_matches_manifest_and_wrong_one_is_rejected(tmp_path, monkeypatch):
    cert = b"\x30\x82synthetic-cert"
    apk = tmp_path / "v2.apk"
    with_v2_block(make_unsigned_apk(tmp_path / "base.apk"), apk, cert)
    fp = hashlib.sha256(cert).hexdigest()
    m = {k: "x" for k in va.REQUIRED}
    m.update(apkSha256=ai.sha256_file(apk), signingCertificateSha256=fp, versionCode=1, apkFilename="v2.apk")
    mp = tmp_path / "m.json"
    mp.write_text(json.dumps(m))
    assert va.verify(mp, apk)[0] == va.HASH_OK_UNVALIDATED
    m["signingCertificateSha256"] = "c" * 64
    mp.write_text(json.dumps(m))
    assert va.verify(mp, apk)[0] == va.SIG_MISMATCH
