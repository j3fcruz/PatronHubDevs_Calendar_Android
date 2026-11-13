"""Source documents -> DRAFT records. Drafts are never publishable; they need human review."""
from __future__ import annotations

import re
from pathlib import Path

from .canonical import canonical_bytes, sha256_hex
from .extract import check_row, extract, html_to_text

NATIONAL_AREA = {"id": "PH", "scope": "NATIONAL", "name": "Philippines", "filipinoName": "Pilipinas", "parentId": None}
SOURCE_FIELDS = ["id", "type", "number", "series", "title", "issuingAuthority", "signedDate",
                 "url", "retrievedAt", "sha256", "retrievalMethod"]


class DraftError(Exception):
    pass


def slugify(name: str) -> str:
    s = re.sub(r"[^a-z0-9]+", "-", name.lower().replace("'", "")).strip("-")
    return s or "holiday"


def holiday_id(d: str, name: str) -> str:
    return f"ph-{d}-{slugify(name)}"


def draft_hash(draft: dict) -> str:
    return sha256_hex(canonical_bytes(draft))


def build_draft(manifest: dict, sources_dir: Path, amendments: list[dict] | None = None,
                generated_at: str = "", only: set[str] | None = None) -> dict:
    """[only] limits the draft to the given source ids (e.g. a single new Eid proclamation for a fast release)."""
    corrections = manifest.get("nameCorrections", {})
    holidays: dict[str, dict] = {}
    sources_out = []
    problems_global: list[str] = []

    for src in manifest["sources"]:
        if only is not None and src["id"] not in only:
            continue
        snap = Path(sources_dir) / src["snapshotFile"]
        data = snap.read_bytes()
        if sha256_hex(data) != src["sha256"]:
            raise DraftError(f"{src['id']}: snapshot hash does not match manifest (file changed?)")
        text = data.decode("utf-8", errors="replace")
        ex = extract(html_to_text(text) if snap.suffix == ".html" else text)
        if ex.meta.number != src["number"]:
            raise DraftError(f"{src['id']}: document number {ex.meta.number} != manifest {src['number']}")
        sources_out.append({k: src[k] for k in SOURCE_FIELDS})
        if not ex.rows:
            problems_global.append(f"{src['id']}: no holiday rows extracted")
        for row in ex.rows:
            name = corrections.get(row.name, row.name)
            d = row.as_date().isoformat() if _valid(row) else f"{row.year}-{row.month:02d}-{row.day:02d}"
            hid = holiday_id(d, name)
            problems = check_row(row, ex.recitals)
            if hid in holidays:
                problems.append(f"duplicate id also produced by {holidays[hid]['sourceId']}")
                holidays[hid]["draft"]["problems"].append(f"duplicate id also produced by {src['id']}")
            note = f"name corrected from '{row.name}'" if name != row.name else None
            holidays[hid] = {
                "id": hid, "date": d, "name": name, "filipinoName": None, "category": row.category,
                "scope": "NATIONAL", "areaIds": ["PH"], "proclamationNumber": src["number"],
                "sourceId": src["id"], "verificationStatus": "PENDING_VERIFICATION", "lastVerifiedAt": None,
                "changes": [{"type": "ADDED", "sourceId": src["id"], "effectiveDate": None, "previous": None, "note": note}],
                "draft": {"problems": problems, "evidence": row.raw},
            }

    for am in amendments or []:
        h = holidays.get(am["holidayId"])
        if h is None:
            raise DraftError(f"amendment references unknown holiday {am['holidayId']}")
        if am["sourceId"] not in {s["id"] for s in sources_out}:
            raise DraftError(f"amendment references unknown source {am['sourceId']}")
        if am["type"] not in ("CORRECTED", "CANCELLED"):
            raise DraftError("amendment type must be CORRECTED or CANCELLED")
        previous = {"date": h["date"], "name": h["name"], "category": h["category"]}
        for field_, value in (am.get("set") or {}).items():
            if field_ not in ("date", "name", "category"):
                raise DraftError(f"amendment may only set date, name or category (got {field_})")
            h[field_] = value
        h["verificationStatus"] = "PENDING_VERIFICATION"
        h["changes"].append({"type": am["type"], "sourceId": am["sourceId"],
                             "effectiveDate": am.get("effectiveDate"), "previous": previous, "note": am.get("note")})
        h["draft"]["amended"] = am["type"]

    return {
        "draftVersion": 1,
        "generatedAt": generated_at,
        "areas": [NATIONAL_AREA],
        "sources": sources_out,
        "holidays": sorted(holidays.values(), key=lambda h: (h["date"], h["id"])),
        "globalProblems": problems_global,
    }


def _valid(row) -> bool:
    try:
        row.as_date()
        return True
    except ValueError:
        return False
