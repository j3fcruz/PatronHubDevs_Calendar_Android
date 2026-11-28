#!/usr/bin/env python3
"""Create the release integrity manifest for a FINAL, SIGNED release APK.

  python make_manifest.py --apk app-release.apk --out-dir out --app-name Calendar --package com.x.y \
      --version-name 1.0.0 --version-code 1 [--channel release] [--build-timestamp 2026-11-26T08:00:00Z]

Writes <apk name>.manifest.json and <apk name>.sha256 next to each other. The manifest holds no secrets. Publish it
through an official channel that is separate from the APK itself, because a checksum delivered with the file it
describes proves nothing.
"""
from __future__ import annotations

import argparse
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import apkintegrity as ai  # noqa: E402

SCHEMA = 1


def build_manifest(apk: Path, *, app_name: str, package: str, version_name: str, version_code: int,
                   channel: str, timestamp: str, apksigner: str | None = None) -> dict:
    ai.check_apk_file(apk)
    certs, method = ai.signing_certificate_sha256(apk, apksigner)
    if not certs:
        raise ai.ApkError("the APK is not signed (no v1/v2/v3 signature found); sign it before creating a manifest")
    if len(set(certs)) != 1:
        raise ai.ApkError(f"the APK has several different signing certificates: {sorted(set(certs))}")
    return {
        "schema": SCHEMA,
        "publisher": ai.PUBLISHER,
        "applicationName": app_name,
        "packageId": package,
        "versionName": version_name,
        "versionCode": version_code,
        "apkFilename": apk.name,
        "apkSha256": ai.sha256_file(apk),
        "signingCertificateSha256": certs[0],
        "buildTimestampUtc": timestamp,
        "releaseChannel": channel,
    }


def utc_now() -> str:
    epoch = os.environ.get("SOURCE_DATE_EPOCH")
    now = datetime.fromtimestamp(int(epoch), timezone.utc) if epoch else datetime.now(timezone.utc)
    return now.replace(microsecond=0).strftime("%Y-%m-%dT%H:%M:%SZ")


def main(argv: list[str] | None = None) -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--apk", required=True)
    p.add_argument("--out-dir", required=True)
    p.add_argument("--app-name", required=True)
    p.add_argument("--package", required=True)
    p.add_argument("--version-name", required=True)
    p.add_argument("--version-code", required=True, type=int)
    p.add_argument("--channel", default="release")
    p.add_argument("--build-timestamp", default=None, help="UTC, e.g. 2026-11-26T08:00:00Z (default: now / SOURCE_DATE_EPOCH)")
    p.add_argument("--apksigner", default=None, help="path to apksigner (optional; also read from APKSIGNER / ANDROID_HOME)")
    a = p.parse_args(argv)
    apk = Path(a.apk)
    try:
        manifest = build_manifest(
            apk, app_name=a.app_name, package=a.package, version_name=a.version_name, version_code=a.version_code,
            channel=a.channel, timestamp=a.build_timestamp or utc_now(), apksigner=a.apksigner,
        )
    except ai.ApkError as e:
        print(f"ERROR: {e}", file=sys.stderr)
        return 1
    out = Path(a.out_dir)
    out.mkdir(parents=True, exist_ok=True)
    mpath = out / f"{apk.name}.manifest.json"
    mpath.write_text(json.dumps(manifest, indent=2, sort_keys=True) + "\n", encoding="utf-8", newline="\n")
    (out / f"{apk.name}.sha256").write_text(f"{manifest['apkSha256']}  {apk.name}\n", encoding="ascii", newline="\n")
    print(f"manifest : {mpath}")
    print(f"apk      : {apk.name}")
    print(f"sha256   : {manifest['apkSha256']}")
    print(f"cert     : {manifest['signingCertificateSha256']}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
