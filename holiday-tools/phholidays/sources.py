"""Source evidence: fetching, hashing and the sources manifest."""
from __future__ import annotations

import json
import urllib.request
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import urlparse

from .canonical import sha256_hex
from .extract import ExtractionError, extract, html_to_text

ISSUER = "Office of the President of the Philippines"
ALLOWED_HOSTS = {"lawphil.net", "www.lawphil.net", "officialgazette.gov.ph", "www.officialgazette.gov.ph",
                 "pco.gov.ph", "www.pco.gov.ph", "elibrary.judiciary.gov.ph"}
MAX_BYTES = 5_000_000


class SourceError(Exception):
    pass


def check_url(url: str) -> None:
    u = urlparse(url)
    if u.scheme != "https":
        raise SourceError("only https URLs are allowed")
    if u.hostname not in ALLOWED_HOSTS:
        raise SourceError(f"host {u.hostname!r} is not an allowed authoritative source")


def utc_now() -> str:
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def fetch_raw(url: str, timeout: int = 30) -> bytes:
    check_url(url)
    req = urllib.request.Request(url, headers={"User-Agent": "phholidays-builder/1.0"})
    with urllib.request.urlopen(req, timeout=timeout) as r:  # noqa: S310 (scheme/host checked above)
        check_url(r.geturl())  # a redirect must not leave the allow-list
        data = r.read(MAX_BYTES + 1)
    if len(data) > MAX_BYTES:
        raise SourceError("document exceeds size limit")
    return data


def document_text(data: bytes, is_html: bool) -> str:
    text = data.decode("utf-8", errors="replace")
    return html_to_text(text) if is_html else text


def load_manifest(path: Path) -> dict:
    if Path(path).exists():
        return json.loads(Path(path).read_text(encoding="utf-8"))
    return {"sources": [], "nameCorrections": {}}


def save_manifest(path: Path, manifest: dict) -> None:
    Path(path).write_text(json.dumps(manifest, indent=2, ensure_ascii=False, sort_keys=True) + "\n", encoding="utf-8")


def make_entry(url: str, data: bytes, text: str, method: str, retrieved_at: str, snapshot_file: str | None) -> dict:
    """Builds a manifest entry. The hash covers the exact bytes that were stored/retrieved."""
    check_url(url)
    try:
        meta = extract(text).meta
    except ExtractionError as e:
        raise SourceError(f"cannot read document metadata: {e}") from e
    return {
        "id": f"proc-{meta.number}-{meta.series}",
        "type": "PROCLAMATION",
        "number": meta.number,
        "series": meta.series,
        "title": meta.title,
        "issuingAuthority": ISSUER,
        "signedDate": meta.signed_date,
        "url": url,
        "retrievedAt": retrieved_at,
        "sha256": sha256_hex(data),
        "retrievalMethod": method,
        "snapshotFile": snapshot_file,
    }


def upsert_entry(manifest: dict, entry: dict) -> None:
    manifest["sources"] = [s for s in manifest["sources"] if s["id"] != entry["id"]] + [entry]
    manifest["sources"].sort(key=lambda s: s["id"])
