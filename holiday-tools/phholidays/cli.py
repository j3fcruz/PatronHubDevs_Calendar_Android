"""Command line: ingest/fetch -> draft -> review-init -> (human edits approvals) -> release -> sign -> verify."""
from __future__ import annotations

import argparse
import getpass
import json
import os
import shutil
import sys
from pathlib import Path

from . import signing
from .canonical import canonical_bytes, sha256_hex
from . import crosscheck
from .draft import build_draft, draft_hash
from .release import ReleaseError, build_dataset, last_version, record_release, write_release
from .review import init_approvals
from .sources import (SourceError, document_text, fetch_raw, load_manifest, make_entry, save_manifest,
                      upsert_entry, utc_now)
from .validate import validate_dataset

ROOT = Path(__file__).resolve().parent.parent
SOURCES = ROOT / "sources"
MANIFEST = SOURCES / "manifest.json"
DRAFT = ROOT / "drafts" / "draft.json"
AMENDMENTS = SOURCES / "amendments.json"
APPROVALS = ROOT / "review" / "approvals.json"
INDEX = ROOT / "releases" / "index.json"


def _passphrase() -> bytes | None:
    p = os.environ.get("PH_KEY_PASSPHRASE")
    return p.encode() if p else None


def _read_json(path: Path):
    return json.loads(Path(path).read_text(encoding="utf-8"))


def cmd_ingest(a) -> int:
    """Register a document you already saved (offline mode)."""
    src = Path(a.file)
    data = src.read_bytes()
    dest_rel = f"snapshots/{src.name}" if src.suffix != ".html" else f"raw/{src.name}"
    dest = SOURCES / dest_rel
    dest.parent.mkdir(parents=True, exist_ok=True)
    if src.resolve() != dest.resolve():
        shutil.copyfile(src, dest)
    text = document_text(data, src.suffix == ".html")
    entry = make_entry(a.url, data, text, a.method, a.retrieved_at or utc_now(), dest_rel)
    manifest = load_manifest(MANIFEST); upsert_entry(manifest, entry); save_manifest(MANIFEST, manifest)
    print(f"ingested {entry['id']} sha256={entry['sha256']}")
    return 0


def cmd_fetch(a) -> int:
    """Download the raw document over HTTPS from an allow-listed authoritative host."""
    data = fetch_raw(a.url)
    name = a.url.rstrip("/").rsplit("/", 1)[-1] or "document"
    if not name.endswith(".html"):
        name += ".html"
    dest = SOURCES / "raw" / name
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_bytes(data)
    entry = make_entry(a.url, data, document_text(data, True), "http_raw", utc_now(), f"raw/{name}")
    manifest = load_manifest(MANIFEST); upsert_entry(manifest, entry); save_manifest(MANIFEST, manifest)
    print(f"fetched {entry['id']} sha256={entry['sha256']} ({len(data)} bytes)")
    return 0


def cmd_draft(a) -> int:
    manifest = load_manifest(MANIFEST)
    amendments = _read_json(AMENDMENTS) if AMENDMENTS.exists() else []
    draft = build_draft(manifest, SOURCES, amendments, generated_at=a.generated_at or utc_now(),
                        only=set(a.only) if a.only else None)
    DRAFT.parent.mkdir(parents=True, exist_ok=True)
    DRAFT.write_text(json.dumps(draft, indent=2, ensure_ascii=False, sort_keys=True) + "\n", encoding="utf-8")
    bad = [h for h in draft["holidays"] if h["draft"]["problems"]]
    print(f"draft: {len(draft['holidays'])} records, {len(bad)} with problems -> {DRAFT}")
    for h in bad:
        print(f"  ! {h['id']}: {'; '.join(h['draft']['problems'])}")
    print(f"draft sha256 {draft_hash(draft)}")
    return 0


def cmd_crosscheck(a) -> int:
    """Report-only comparison with a third-party API. Never modifies the dataset."""
    ds = _read_json(a.dataset)
    try:
        rep = crosscheck.run(a.provider, ds, a.year)
    except crosscheck.CrosscheckError as e:
        print(f"crosscheck: {e}", file=sys.stderr)
        return 2
    out = json.dumps(rep.as_dict(), indent=2, ensure_ascii=False)
    if a.out:
        Path(a.out).write_text(out + "\n", encoding="utf-8")
    print(out)
    return 0


def cmd_review_init(a) -> int:
    if APPROVALS.exists() and not a.force:
        print(f"{APPROVALS} exists; use --force to overwrite (this discards decisions)", file=sys.stderr)
        return 2
    approvals = init_approvals(_read_json(DRAFT))
    APPROVALS.parent.mkdir(parents=True, exist_ok=True)
    APPROVALS.write_text(json.dumps(approvals, indent=2, ensure_ascii=False, sort_keys=True) + "\n", encoding="utf-8")
    print(f"wrote {APPROVALS}: set reviewer, reviewedAt and a decision (approved/excluded) for every record")
    return 0


def cmd_validate(a) -> int:
    errors = validate_dataset(_read_json(a.dataset))
    for e in errors:
        print("ERROR", e)
    print("valid" if not errors else f"{len(errors)} error(s)")
    return 1 if errors else 0


def cmd_keygen(a) -> int:
    try:
        pub, kid = signing.generate_keypair(Path(a.private_key), _passphrase())
    except signing.KeyError_ as e:
        print(f"keygen refused: {e}", file=sys.stderr)
        return 2
    Path(a.public_key_out).write_text(signing.public_key_line(pub), encoding="utf-8")
    print(f"keyId {kid}\nprivate key: {a.private_key} (BACK IT UP OFFLINE; never commit it)\npublic key line -> {a.public_key_out}")
    return 0


def _sign_into(out_dir: Path, key_path: Path) -> str:
    priv = signing.load_private(key_path, _passphrase())
    data = (out_dir / "dataset.json").read_bytes()
    (out_dir / "dataset.sig").write_text(signing.encode_signature(signing.sign(data, priv)), encoding="ascii")
    (out_dir / "public_key.txt").write_text(signing.public_key_line(signing.public_raw(priv)), encoding="utf-8")
    return signing.key_id(signing.public_raw(priv))


def cmd_release(a) -> int:
    draft = _read_json(DRAFT)
    approvals = _read_json(APPROVALS) if a.channel == "production" and Path(APPROVALS).exists() else None
    priv = signing.load_private(Path(a.sign_key), _passphrase())
    kid = signing.key_id(signing.public_raw(priv))
    published = a.published_at or utc_now()
    try:
        ds, excluded = build_dataset(draft, approvals, channel=a.channel, version=a.version, published_at=published,
                                     key_id=kid, previous_version=last_version(INDEX, a.channel),
                                     dev_unreviewed=a.dev_unreviewed)
    except ReleaseError as e:
        print(f"RELEASE REFUSED: {e}", file=sys.stderr)
        return 2
    out = Path(a.out_dir)
    path, digest = write_release(ds, out)
    _sign_into(out, Path(a.sign_key))
    record_release(INDEX, {"version": a.version, "channel": a.channel, "sha256": digest, "publishedAt": published})
    print(f"released {a.channel} dataset {a.version}: {len(ds['holidays'])} holidays, {len(excluded)} excluded")
    for hid, why in excluded.items():
        print(f"  excluded {hid}: {why}")
    print(f"{path} sha256={digest}\nsigned with key {kid}")
    return 0


def cmd_sign(a) -> int:
    kid = _sign_into(Path(a.out_dir), Path(a.private_key))
    print(f"signed {a.out_dir}/dataset.json with key {kid}")
    return 0


def cmd_verify(a) -> int:
    data = Path(a.dataset).read_bytes()
    keys = signing.parse_public_key_file(Path(a.public_key).read_text(encoding="utf-8"))
    try:
        sig = signing.decode_signature(Path(a.sig).read_text(encoding="ascii"))
    except ValueError as e:
        print(f"BAD SIGNATURE FILE: {e}", file=sys.stderr)
        return 1
    ds = json.loads(data.decode("utf-8"))
    kid = ds.get("release", {}).get("keyId")
    ok = kid in keys and signing.verify(data, sig, keys[kid])
    errors = validate_dataset(ds) if ok else ["signature invalid or key unknown"]
    canonical_ok = canonical_bytes(ds) == data
    for e in errors:
        print("ERROR", e)
    if ok and not canonical_ok:
        print("ERROR file is not in canonical form")
    good = ok and not errors and canonical_ok
    print("OK: signature valid, schema valid, canonical form" if good else "VERIFICATION FAILED")
    return 0 if good else 1


def main(argv=None) -> int:
    p = argparse.ArgumentParser(prog="phholidays")
    sub = p.add_subparsers(dest="cmd", required=True)
    s = sub.add_parser("ingest"); s.add_argument("--url", required=True); s.add_argument("--file", required=True)
    s.add_argument("--method", default="http_raw", choices=["http_raw", "web_fetch_text_snapshot"])
    s.add_argument("--retrieved-at"); s.set_defaults(fn=cmd_ingest)
    s = sub.add_parser("fetch"); s.add_argument("--url", required=True); s.set_defaults(fn=cmd_fetch)
    s = sub.add_parser("draft"); s.add_argument("--generated-at"); s.add_argument("--only", nargs="+", metavar="SOURCE_ID")
    s.set_defaults(fn=cmd_draft)
    s = sub.add_parser("crosscheck"); s.add_argument("--dataset", required=True); s.add_argument("--year", type=int, required=True)
    s.add_argument("--provider", choices=sorted(crosscheck.ALLOWED), required=True); s.add_argument("--out"); s.set_defaults(fn=cmd_crosscheck)
    s = sub.add_parser("review-init"); s.add_argument("--force", action="store_true"); s.set_defaults(fn=cmd_review_init)
    s = sub.add_parser("validate"); s.add_argument("--dataset", required=True); s.set_defaults(fn=cmd_validate)
    s = sub.add_parser("keygen"); s.add_argument("--private-key", required=True)
    s.add_argument("--public-key-out", required=True); s.set_defaults(fn=cmd_keygen)
    s = sub.add_parser("release"); s.add_argument("--channel", choices=["production", "dev"], default="production")
    s.add_argument("--version", required=True); s.add_argument("--published-at")
    s.add_argument("--sign-key", required=True); s.add_argument("--out-dir", required=True)
    s.add_argument("--dev-unreviewed", action="store_true"); s.set_defaults(fn=cmd_release)
    s = sub.add_parser("sign"); s.add_argument("--private-key", required=True); s.add_argument("--out-dir", required=True)
    s.set_defaults(fn=cmd_sign)
    s = sub.add_parser("verify"); s.add_argument("--dataset", required=True); s.add_argument("--sig", required=True)
    s.add_argument("--public-key", required=True); s.set_defaults(fn=cmd_verify)
    a = p.parse_args(argv)
    try:
        return a.fn(a)
    except (SourceError, signing.KeyError_, FileNotFoundError, crosscheck.CrosscheckError) as e:
        print(f"error: {e}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
