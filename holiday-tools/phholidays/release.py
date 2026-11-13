"""Reviewed draft -> canonical dataset bytes (+ optional signature). The only path to a releasable file."""
from __future__ import annotations

import json
from datetime import date
from pathlib import Path

from .canonical import canonical_bytes, sha256_hex
from .review import ReviewError, approvals_hash, auto_dev_decisions, check_reviewer, resolve_decisions
from .validate import validate_dataset
from .versioning import is_newer, parse_version


class ReleaseError(Exception):
    pass


def build_dataset(draft: dict, approvals: dict | None, *, channel: str, version: str, published_at: str,
                  key_id: str, previous_version: str | None, dev_unreviewed: bool = False) -> tuple[dict, dict[str, str]]:
    parse_version(version)
    if not is_newer(version, previous_version):
        raise ReleaseError(f"version {version} is not newer than {previous_version} (downgrade/replay blocked)")
    if draft.get("globalProblems"):
        raise ReleaseError(f"draft has global problems: {draft['globalProblems']}")

    if channel == "production":
        if dev_unreviewed:
            raise ReleaseError("--dev-unreviewed is not allowed for the production channel")
        if approvals is None:
            raise ReleaseError("production release requires a human-reviewed approvals file")
        try:
            check_reviewer(approvals)
            approved, excluded = resolve_decisions(draft, approvals)
        except ReviewError as e:
            raise ReleaseError(f"review gate: {e}") from e
        reviewed_by, reviewed_at, a_hash = approvals["reviewer"].strip(), approvals["reviewedAt"], approvals_hash(approvals)
    elif channel == "dev":
        if not dev_unreviewed:
            raise ReleaseError("dev channel needs --dev-unreviewed (records are NOT human reviewed)")
        approved, excluded = auto_dev_decisions(draft)
        reviewed_by = reviewed_at = a_hash = None
    else:
        raise ReleaseError(f"unknown channel {channel!r}")
    if not approved:
        raise ReleaseError("no approved records")

    ids_sources = {h["sourceId"] for h in approved} | {c["sourceId"] for h in approved for c in h["changes"]}
    now_sources = {s["id"]: s for s in draft["sources"]}
    holidays = []
    for h in approved:
        rec = dict(h)
        src = now_sources[h["sourceId"]]
        rec["lastVerifiedAt"] = src["retrievedAt"]
        last = rec["changes"][-1]["type"]
        rec["verificationStatus"] = {"ADDED": "OFFICIAL", "CORRECTED": "CORRECTED", "CANCELLED": "CANCELLED"}[last]
        holidays.append(rec)
    holidays.sort(key=lambda r: (r["date"], r["id"]))

    years = [int(r["date"][:4]) for r in holidays]
    ds = {
        "schemaVersion": 1,
        "dataset": {"id": "ph-holidays", "version": version, "publishedAt": published_at, "country": "PH",
                    "timezone": "Asia/Manila",
                    "coverage": {"from": date(min(years), 1, 1).isoformat(), "to": date(max(years), 12, 31).isoformat()}},
        "release": {"channel": channel, "reviewedBy": reviewed_by, "reviewedAt": reviewed_at,
                    "approvalsSha256": a_hash, "keyId": key_id},
        "areas": draft["areas"],
        "sources": sorted((now_sources[i] for i in ids_sources), key=lambda s: s["id"]),
        "holidays": holidays,
    }
    errors = validate_dataset(ds)
    if errors:
        raise ReleaseError("dataset failed validation:\n  " + "\n  ".join(errors))
    return ds, excluded


def write_release(ds: dict, out_dir: Path) -> tuple[Path, str]:
    out_dir = Path(out_dir)
    out_dir.mkdir(parents=True, exist_ok=True)
    data = canonical_bytes(ds)
    path = out_dir / "dataset.json"
    path.write_bytes(data)
    return path, sha256_hex(data)


def last_version(index_path: Path, channel: str) -> str | None:
    if not Path(index_path).exists():
        return None
    entries = [e for e in json.loads(Path(index_path).read_text(encoding="utf-8")) if e["channel"] == channel]
    return max((e["version"] for e in entries), key=parse_version, default=None)


def record_release(index_path: Path, entry: dict) -> None:
    p = Path(index_path)
    entries = json.loads(p.read_text(encoding="utf-8")) if p.exists() else []
    entries.append(entry)
    p.write_text(json.dumps(entries, indent=2, sort_keys=True) + "\n", encoding="utf-8")
