"""Human review gate. A draft only becomes releasable through an approvals file that binds to it."""
from __future__ import annotations

import re

from .canonical import canonical_bytes, sha256_hex
from .draft import draft_hash

CATEGORIES = {"REGULAR", "SPECIAL_NON_WORKING", "SPECIAL_WORKING", "ADDITIONAL_SPECIAL_NON_WORKING"}
NOT_A_HUMAN = {"automated", "auto", "bot", "ai", "claude", "script", "ci", "none", "unknown", "reviewer"}
_TS = re.compile(r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z$")


class ReviewError(Exception):
    pass


def init_approvals(draft: dict) -> dict:
    """Template the reviewer must fill in. Everything starts as 'pending'."""
    return {
        "draftSha256": draft_hash(draft),
        "reviewer": None,
        "reviewedAt": None,
        "decisions": {
            h["id"]: {
                "decision": "pending",
                "reason": None,
                "resolution": None,  # {"category": "...", "note": "..."} when the draft lists problems
                "problems": h["draft"]["problems"],
                "evidence": h["draft"]["evidence"],
            }
            for h in draft["holidays"]
        },
    }


def approvals_hash(approvals: dict) -> str:
    return sha256_hex(canonical_bytes(approvals))


def check_reviewer(approvals: dict) -> None:
    who = (approvals.get("reviewer") or "").strip()
    if len(who) < 3 or who.lower() in NOT_A_HUMAN:
        raise ReviewError("approvals.reviewer must name the human reviewer")
    if not _TS.match(approvals.get("reviewedAt") or ""):
        raise ReviewError("approvals.reviewedAt must be a UTC timestamp like 2026-11-10T03:00:00Z")


def resolve_decisions(draft: dict, approvals: dict) -> tuple[list[dict], dict[str, str]]:
    """Returns (approved draft records with resolutions applied, {excluded id: reason}). Raises on any gap."""
    if approvals.get("draftSha256") != draft_hash(draft):
        raise ReviewError("approvals were made for a different draft (hash mismatch); re-review")
    decisions = approvals.get("decisions", {})
    ids = {h["id"] for h in draft["holidays"]}
    if set(decisions) != ids:
        raise ReviewError("approvals do not cover exactly the records in the draft")
    approved, excluded = [], {}
    for h in draft["holidays"]:
        dec = decisions[h["id"]]
        kind = dec.get("decision")
        if kind == "pending":
            raise ReviewError(f"{h['id']}: still pending review")
        if kind == "excluded":
            if not (dec.get("reason") or "").strip():
                raise ReviewError(f"{h['id']}: exclusion needs a reason")
            excluded[h["id"]] = dec["reason"].strip()
        elif kind == "approved":
            rec = {k: v for k, v in h.items() if k != "draft"}
            rec["changes"] = [dict(c) for c in h["changes"]]
            if h["draft"]["problems"]:
                res = dec.get("resolution") or {}
                if len((res.get("note") or "").strip()) < 10:
                    raise ReviewError(f"{h['id']}: has problems {h['draft']['problems']} - approval needs resolution.note")
                if any("classification conflict" in p for p in h["draft"]["problems"]):
                    if res.get("category") not in CATEGORIES:
                        raise ReviewError(f"{h['id']}: classification conflict needs resolution.category")
                    rec["category"] = res["category"]
                rec["changes"][0]["note"] = (rec["changes"][0]["note"] + "; " if rec["changes"][0]["note"] else "") + res["note"].strip()
            approved.append(rec)
        else:
            raise ReviewError(f"{h['id']}: unknown decision {kind!r}")
    return approved, excluded


def auto_dev_decisions(draft: dict) -> tuple[list[dict], dict[str, str]]:
    """DEV CHANNEL ONLY: no human review. Records with any problem are excluded, never guessed."""
    approved, excluded = [], {}
    for h in draft["holidays"]:
        if h["draft"]["problems"]:
            excluded[h["id"]] = "dev bundle: auto-excluded because of unresolved problems: " + "; ".join(h["draft"]["problems"])
        else:
            approved.append({k: v for k, v in h.items() if k != "draft"})
    return approved, excluded
