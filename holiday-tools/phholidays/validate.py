"""Strict validation: JSON Schema first, then the semantic rules a schema cannot express."""
from __future__ import annotations

import json
from datetime import date
from pathlib import Path

from jsonschema import Draft202012Validator

SCHEMA_PATH = Path(__file__).resolve().parent.parent / "schema" / "holiday-dataset.schema.json"
_SCHEMA = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))
_VALIDATOR = Draft202012Validator(_SCHEMA)


def _d(s):
    try:
        return date.fromisoformat(s)
    except (TypeError, ValueError):
        return None


def validate_dataset(ds: dict) -> list[str]:
    """Returns a list of human-readable errors; empty means valid."""
    errors = [f"schema: {'/'.join(map(str, e.absolute_path)) or '<root>'}: {e.message}"
              for e in sorted(_VALIDATOR.iter_errors(ds), key=lambda e: list(map(str, e.absolute_path)))]
    if errors:
        return errors  # semantic checks assume a well-formed shape

    areas = {a["id"]: a for a in ds["areas"]}
    sources = {s["id"]: s for s in ds["sources"]}
    if len(areas) != len(ds["areas"]):
        errors.append("duplicate area id")
    if len(sources) != len(ds["sources"]):
        errors.append("duplicate source id")
    for a in ds["areas"]:
        if a["parentId"] is not None and a["parentId"] not in areas:
            errors.append(f"area {a['id']}: unknown parent {a['parentId']}")
    for s in ds["sources"]:
        if _d(s["signedDate"]) is None:
            errors.append(f"source {s['id']}: invalid signedDate")
        if str(s["series"]) != s["signedDate"][:4]:
            errors.append(f"source {s['id']}: series {s['series']} does not match signedDate")
    cov_from, cov_to = _d(ds["dataset"]["coverage"]["from"]), _d(ds["dataset"]["coverage"]["to"])
    if cov_from is None or cov_to is None or cov_to < cov_from:
        errors.append("coverage: invalid or inverted range")
    rel = ds["release"]
    if rel["channel"] == "production" and (not rel["reviewedBy"] or not rel["reviewedAt"] or not rel["approvalsSha256"]):
        errors.append("release: production channel requires reviewedBy, reviewedAt and approvalsSha256")

    seen_ids: set[str] = set()
    live: dict[tuple, dict] = {}
    for h in ds["holidays"]:
        hid = h["id"]
        if hid in seen_ids:
            errors.append(f"{hid}: duplicate holiday id")
        seen_ids.add(hid)
        d = _d(h["date"])
        if d is None:
            errors.append(f"{hid}: invalid date {h['date']}")
            continue
        if cov_from and cov_to and not (cov_from <= d <= cov_to):
            errors.append(f"{hid}: date outside dataset coverage")
        src = sources.get(h["sourceId"])
        if src is None:
            errors.append(f"{hid}: unknown source {h['sourceId']}")
        elif src["number"] != h["proclamationNumber"] and h["changes"][-1]["sourceId"] == h["sourceId"]:
            errors.append(f"{hid}: proclamationNumber {h['proclamationNumber']} does not match source {src['number']}")
        for ch in h["changes"]:
            if ch["sourceId"] not in sources:
                errors.append(f"{hid}: change references unknown source {ch['sourceId']}")
            if ch["effectiveDate"] is not None and _d(ch["effectiveDate"]) is None:
                errors.append(f"{hid}: invalid change effectiveDate")
            if ch["previous"] is not None and _d(ch["previous"]["date"]) is None:
                errors.append(f"{hid}: invalid previous.date")
        if h["changes"][0]["type"] != "ADDED":
            errors.append(f"{hid}: first change must be ADDED")
        if (h["verificationStatus"] == "CANCELLED") != (h["changes"][-1]["type"] == "CANCELLED"):
            errors.append(f"{hid}: CANCELLED status and last change type disagree")
        if h["verificationStatus"] == "OFFICIAL" and h["lastVerifiedAt"] is None:
            errors.append(f"{hid}: OFFICIAL record needs lastVerifiedAt")
        if h["verificationStatus"] == "OFFICIAL" and any(c["type"] != "ADDED" for c in h["changes"]):
            errors.append(f"{hid}: amended record cannot be OFFICIAL; use CORRECTED or CANCELLED")
        # scope / area consistency
        for aid in h["areaIds"]:
            a = areas.get(aid)
            if a is None:
                errors.append(f"{hid}: unknown area {aid}")
            elif a["scope"] != h["scope"]:
                errors.append(f"{hid}: scope {h['scope']} does not match area {aid} ({a['scope']})")
        if h["scope"] == "NATIONAL" and h["areaIds"] != ["PH"]:
            errors.append(f"{hid}: national holiday must apply to area PH only")
        if h["scope"] != "NATIONAL" and "PH" in h["areaIds"]:
            errors.append(f"{hid}: non-national holiday must not apply to PH")
        if h["verificationStatus"] != "CANCELLED":
            key = (h["date"], h["name"].strip().lower(), tuple(sorted(h["areaIds"])))
            other = live.get(key)
            if other is not None:
                kind = "conflicting classification" if other["category"] != h["category"] else "duplicate record"
                errors.append(f"{hid}: {kind} with {other['id']} (same date, name and area)")
            else:
                live[key] = h
    return errors
