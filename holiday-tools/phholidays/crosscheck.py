"""Cross-check a reviewed dataset against third-party holiday APIs. DISCOVERY ONLY.

Third-party data is never treated as official and never written into the dataset: this module only
produces a discrepancy report for a human to investigate against the primary sources. API keys come from
the environment of the maintainer's machine; they never enter the Android app or the repository.
"""
from __future__ import annotations

import json
import os
import urllib.request
from dataclasses import dataclass, field
from datetime import date
from urllib.parse import quote, urlparse

ALLOWED = {"calendarific": "calendarific.com", "nager": "date.nager.at"}
KEY_ENV = "CALENDARIFIC_API_KEY"


class CrosscheckError(Exception):
    pass


@dataclass(frozen=True)
class ProviderHoliday:
    date: str
    name: str
    types: tuple = ()


@dataclass
class Report:
    provider: str
    year: int
    provider_returned_data: bool
    matched: list = field(default_factory=list)
    only_in_dataset: list = field(default_factory=list)
    only_in_provider: list = field(default_factory=list)
    name_differences: list = field(default_factory=list)

    def as_dict(self) -> dict:
        return {
            "provider": self.provider, "year": self.year, "providerReturnedData": self.provider_returned_data,
            "matched": self.matched, "onlyInDataset": self.only_in_dataset,
            "onlyInProvider": self.only_in_provider, "nameDifferences": self.name_differences,
            "note": "Provider data is NOT official. Verify every discrepancy against the proclamation before acting.",
        }


def build_url(provider: str, year: int, api_key: str | None = None) -> str:
    if provider == "calendarific":
        if not api_key:
            raise CrosscheckError(f"set {KEY_ENV} in your environment (never commit it)")
        return f"https://calendarific.com/api/v2/holidays?api_key={quote(api_key)}&country=PH&year={int(year)}"
    if provider == "nager":
        return f"https://date.nager.at/api/v3/PublicHolidays/{int(year)}/PH"
    raise CrosscheckError(f"unknown provider {provider!r}")


def _check_host(provider: str, url: str) -> None:
    u = urlparse(url)
    if u.scheme != "https" or u.hostname != ALLOWED[provider]:
        raise CrosscheckError("provider URL must be https on the provider's own host")


def parse_calendarific(payload: dict) -> list[ProviderHoliday]:
    items = ((payload or {}).get("response") or {}).get("holidays") or []
    out = []
    for h in items:
        iso = ((h.get("date") or {}).get("iso") or "")[:10]
        if iso:
            out.append(ProviderHoliday(iso, h.get("name", ""), tuple(h.get("type") or ())))
    return out


def parse_nager(payload) -> list[ProviderHoliday]:
    if not isinstance(payload, list):
        return []
    return [ProviderHoliday(h["date"][:10], h.get("name") or h.get("localName", ""), tuple(h.get("types") or ()))
            for h in payload if isinstance(h, dict) and h.get("date")]


def compare(dataset: dict, items: list[ProviderHoliday], year: int, provider: str) -> Report:
    """Pure comparison. National, non-cancelled records of [year] against the provider's list."""
    mine: dict[str, list[str]] = {}
    for h in dataset["holidays"]:
        if h["scope"] == "NATIONAL" and h["verificationStatus"] != "CANCELLED" and h["date"].startswith(str(year)):
            mine.setdefault(h["date"], []).append(h["name"])
    theirs: dict[str, list[ProviderHoliday]] = {}
    for p in items:
        if p.date.startswith(str(year)):
            theirs.setdefault(p.date, []).append(p)
    rep = Report(provider, year, provider_returned_data=bool(theirs))
    for d in sorted(set(mine) | set(theirs)):
        if d in mine and d in theirs:
            rep.matched.append(d)
            a = {n.lower() for n in mine[d]}
            b = {p.name.lower() for p in theirs[d]}
            if not any(x in y or y in x for x in a for y in b):
                rep.name_differences.append({"date": d, "dataset": mine[d], "provider": [p.name for p in theirs[d]]})
        elif d in mine:
            rep.only_in_dataset.append({"date": d, "names": mine[d]})
        else:
            rep.only_in_provider.append({"date": d, "names": [p.name for p in theirs[d]], "types": sorted({t for p in theirs[d] for t in p.types})})
    return rep


def fetch_json(provider: str, url: str, http_get=None):
    _check_host(provider, url)
    if http_get is not None:
        return http_get(url)
    req = urllib.request.Request(url, headers={"User-Agent": "phholidays-crosscheck/1.0"})
    with urllib.request.urlopen(req, timeout=30) as r:  # noqa: S310 (scheme/host checked above)
        _check_host(provider, r.geturl())
        return json.loads(r.read(5_000_000).decode("utf-8"))


def run(provider: str, dataset: dict, year: int, http_get=None, env=os.environ) -> Report:
    url = build_url(provider, year, env.get(KEY_ENV))
    payload = fetch_json(provider, url, http_get)
    items = parse_calendarific(payload) if provider == "calendarific" else parse_nager(payload)
    return compare(dataset, items, year, provider)
