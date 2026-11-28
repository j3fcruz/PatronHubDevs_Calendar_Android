#!/usr/bin/env python3
"""Independently verify an APK against a trusted PatronHubDevs release manifest.

  python verify_apk.py --manifest Calendar-v1.0.apk.manifest.json --apk Calendar-v1.0.apk [--apksigner PATH]
                       [--expected-cert-sha256 <publisher certificate fingerprint from another trusted source>]

Get the manifest from the official PatronHubDevs release page (HTTPS), never from the APK being checked.

Result (exit code):
  VERIFIED - HASH AND SIGNATURE MATCH   (0)  hash equals the manifest AND apksigner validated the signature AND the
                                             signing certificate equals the expected publisher certificate
  HASH MISMATCH                         (1)
  SIGNATURE MISMATCH                    (1)  wrong certificate, invalid signature, or unsigned
  MANIFEST MISSING                      (1)  absent, unreadable or incomplete
  INVALID APK                           (1)
  HASH MATCH - SIGNATURE NOT CRYPTOGRAPHICALLY VERIFIED (2)  hash and certificate match, but apksigner (Android SDK
                                             build-tools) was not found, so the signature itself was not validated
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import apkintegrity as ai  # noqa: E402

REQUIRED = ("publisher", "applicationName", "packageId", "versionName", "versionCode", "apkFilename",
            "apkSha256", "signingCertificateSha256", "buildTimestampUtc", "releaseChannel")

VERIFIED = "VERIFIED - HASH AND SIGNATURE MATCH"
HASH_MISMATCH = "HASH MISMATCH"
SIG_MISMATCH = "SIGNATURE MISMATCH"
NO_MANIFEST = "MANIFEST MISSING"
BAD_APK = "INVALID APK"
HASH_OK_UNVALIDATED = "HASH MATCH - SIGNATURE NOT CRYPTOGRAPHICALLY VERIFIED"


def load_manifest(path: Path) -> dict:
    try:
        m = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, ValueError) as e:
        raise ValueError(f"cannot read manifest: {e}")
    if not isinstance(m, dict):
        raise ValueError("manifest is not a JSON object")
    missing = [k for k in REQUIRED if k not in m]
    if missing:
        raise ValueError(f"manifest lacks fields: {', '.join(missing)}")
    if not ai.is_sha256_hex(m["apkSha256"]) or not ai.is_sha256_hex(m["signingCertificateSha256"]):
        raise ValueError("manifest hashes are not 64-digit lowercase SHA-256 hex")
    return m


def verify(manifest_path: Path, apk: Path, apksigner: str | None = None,
           expected_cert: str | None = None) -> tuple[str, list[str]]:
    notes: list[str] = []
    try:
        m = load_manifest(manifest_path)
    except ValueError as e:
        return NO_MANIFEST, [str(e)]
    try:
        ai.check_apk_file(apk)
    except ai.ApkError as e:
        return BAD_APK, [str(e)]

    actual_hash = ai.sha256_file(apk)
    notes.append(f"apk sha256      : {actual_hash}")
    notes.append(f"manifest sha256 : {m['apkSha256']}")
    if actual_hash != m["apkSha256"]:
        return HASH_MISMATCH, notes
    if apk.name != m["apkFilename"]:
        notes.append(f"note: file name '{apk.name}' differs from the manifest's '{m['apkFilename']}' (hash still matches)")

    expected = ai.normalize_hex(expected_cert) if expected_cert else m["signingCertificateSha256"]
    if expected_cert and not ai.is_sha256_hex(expected):
        return SIG_MISMATCH, notes + ["--expected-cert-sha256 is not a valid SHA-256 fingerprint"]
    if expected_cert and expected != m["signingCertificateSha256"]:
        notes.append("note: --expected-cert-sha256 differs from the certificate recorded in the manifest")

    signer = ai.find_apksigner(apksigner)
    if apksigner and not signer:
        return SIG_MISMATCH, notes + [f"apksigner not found at {apksigner}"]
    if signer:
        ok, certs, out = ai.apksigner_verify(signer, apk)
        method = "apksigner"
        if not ok:
            notes.append("apksigner rejected the signature:")
            notes.extend("  " + line for line in out.strip().splitlines()[:5])
            return SIG_MISMATCH, notes
    else:
        certs, method = ai.signing_certificate_sha256(apk)
    notes.append(f"signing cert    : {', '.join(certs) if certs else '(none)'}  [{method}]")
    if not certs:
        return SIG_MISMATCH, notes + ["the APK is not signed"]
    if set(certs) != {expected}:
        notes.append(f"expected cert   : {expected}")
        return SIG_MISMATCH, notes
    if signer:
        return VERIFIED, notes
    notes.append("apksigner (Android SDK build-tools) was not found: the certificate was read but the signature was not validated.")
    return HASH_OK_UNVALIDATED, notes


def main(argv: list[str] | None = None) -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--manifest", required=True)
    p.add_argument("--apk", required=True)
    p.add_argument("--apksigner", default=None)
    p.add_argument("--expected-cert-sha256", default=None)
    a = p.parse_args(argv)
    status, notes = verify(Path(a.manifest), Path(a.apk), a.apksigner, a.expected_cert_sha256)
    print(status)
    for n in notes:
        print("  " + n)
    return {VERIFIED: 0, HASH_OK_UNVALIDATED: 2}.get(status, 1)


if __name__ == "__main__":
    sys.exit(main())
