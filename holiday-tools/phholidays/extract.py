"""Extract holiday rows from the text of a proclamation, and cross-check them against the recitals.

Works on markdown/plain text (pipe tables) and on raw HTML (converted to the same line form).
Nothing here is trusted on its own: every extracted row goes through human review.
"""
from __future__ import annotations

import re
from dataclasses import dataclass, field
from datetime import date
from html.parser import HTMLParser

MONTHS = ["January", "February", "March", "April", "May", "June", "July", "August",
          "September", "October", "November", "December"]
WEEKDAYS = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]
_MONTH_RE = "|".join(MONTHS)
_WEEKDAY_RE = "|".join(WEEKDAYS)

REGULAR = "REGULAR"
SPECIAL_NON_WORKING = "SPECIAL_NON_WORKING"
SPECIAL_WORKING = "SPECIAL_WORKING"
ADDITIONAL = "ADDITIONAL_SPECIAL_NON_WORKING"
FAMILY = {REGULAR: "REGULAR", SPECIAL_NON_WORKING: "NONWORKING", ADDITIONAL: "NONWORKING",
          SPECIAL_WORKING: "WORKING"}


class _Html2Text(HTMLParser):
    def __init__(self):
        super().__init__()
        self.lines, self._buf, self._row, self._cell, self._skip = [], [], None, None, 0

    def handle_starttag(self, tag, attrs):
        if tag in ("script", "style"):
            self._skip += 1
        elif tag == "tr":
            self._flush(); self._row = []
        elif tag in ("td", "th"):
            self._cell = []
        elif tag in ("p", "div", "br", "h1", "h2", "h3", "h4", "li", "table"):
            self._flush()

    def handle_endtag(self, tag):
        if tag in ("script", "style"):
            self._skip = max(0, self._skip - 1)
        elif tag in ("td", "th") and self._row is not None and self._cell is not None:
            self._row.append(" ".join("".join(self._cell).split())); self._cell = None
        elif tag == "tr" and self._row is not None:
            self.lines.append("| " + " | ".join(self._row) + " |"); self._row = None
        elif tag in ("p", "div", "h1", "h2", "h3", "h4", "li", "table"):
            self._flush()

    def handle_data(self, data):
        if self._skip:
            return
        (self._cell if self._cell is not None else self._buf).append(data)

    def _flush(self):
        text = " ".join("".join(self._buf).split())
        if text:
            self.lines.append(text)
        self._buf = []

    def close(self):
        super().close(); self._flush()


def html_to_text(html: str) -> str:
    p = _Html2Text(); p.feed(html); p.close()
    return "\n".join(p.lines)


def normalize_lines(text: str) -> list[str]:
    out = []
    for raw in text.splitlines():
        s = raw.strip()
        while s.startswith(">"):
            s = s[1:].strip()
        s = s.replace("**", "").replace("\\[", "[").replace("\\]", "]")
        s = re.sub(r"<br\s*/?>", " ", s)
        out.append(re.sub(r"\s+", " ", s).strip())
    return out


def classify_heading(text: str) -> str | None:
    t = text.lower()
    if "additional special" in t:
        return ADDITIONAL
    if "special (working)" in t or "special working" in t:
        return SPECIAL_WORKING
    if "special (non-working)" in t or "special non-working" in t:
        return SPECIAL_NON_WORKING
    if "regular holiday" in t:
        return REGULAR
    return None


@dataclass
class Row:
    name: str
    year: int
    month: int
    day: int
    category: str
    weekday_hint: str | None = None
    rule_hint: str | None = None
    raw: str = ""
    problems: list[str] = field(default_factory=list)

    def as_date(self) -> date:
        return date(self.year, self.month, self.day)


@dataclass
class DocMeta:
    number: str
    series: int
    signed_date: str
    title: str


@dataclass
class Extracted:
    meta: DocMeta
    rows: list[Row]
    recitals: list[str]


class ExtractionError(ValueError):
    pass


def parse_meta(lines: list[str]) -> DocMeta:
    joined = " ".join(lines)
    m = re.search(r"PROCLAMATION NO\.?\s*(\d+)[\s,\]]*([A-Za-z]+)\s+(\d{1,2}),?\s+(\d{4})", joined)
    if not m or m.group(2).capitalize() not in MONTHS:
        raise ExtractionError("proclamation number/date not found")
    month = MONTHS.index(m.group(2).capitalize()) + 1
    signed = date(int(m.group(4)), month, int(m.group(3))).isoformat()
    title = next((l for l in lines if l.upper().startswith("DECLARING")), None)
    if not title:
        raise ExtractionError("title ('DECLARING ...') not found")
    return DocMeta(number=m.group(1), series=int(m.group(4)), signed_date=signed, title=title)


_SINGLE = re.compile(
    rf"DECLARING\s+(?:{_WEEKDAY_RE}),?\s+(\d{{1,2}})\s+({_MONTH_RE})\s+(\d{{4}}),?\s+A\s+"
    r"(REGULAR HOLIDAY|SPECIAL \(NON-WORKING\) DAY|SPECIAL \(WORKING\) DAY)", re.I)
_OBSERVANCE = re.compile(r"IN OBSERVANCE OF (?:THE )?(EID'L (?:FITR|ADHA))", re.I)


def extract(text: str) -> Extracted:
    lines = normalize_lines(text)
    meta = parse_meta(lines)
    recitals = [l for l in lines if l.upper().startswith("WHEREAS")]
    rows: list[Row] = []

    year_m = re.search(r"FOR THE YEAR (\d{4})", meta.title, re.I)
    section = None
    for line in lines:
        h = re.match(r"^[A-D]\.\s+(.+)$", line)
        if h:
            section = classify_heading(h.group(1))
            continue
        if not line.startswith("|") or re.match(r"^\|[\s\-:|]+\|$", line) or section is None or not year_m:
            continue
        cells = [c.strip() for c in line.strip("|").split("|")]
        name = cells[0]
        rest = " ".join(cells[1:])
        dm = re.search(rf"(\d{{1,2}})\s+({_MONTH_RE})\b", rest)
        if not dm:
            continue
        wd = re.search(rf"\(({_WEEKDAY_RE})\)", rest)
        rule = re.search(rf"\(Last ({_WEEKDAY_RE}) of ({_MONTH_RE})\)", rest)
        rows.append(Row(
            name=name, year=int(year_m.group(1)), month=MONTHS.index(dm.group(2)) + 1,
            day=int(dm.group(1)), category=section, weekday_hint=wd.group(1) if wd else None,
            rule_hint=f"Last {rule.group(1)} of {rule.group(2)}" if rule else None, raw=line))

    if not rows:
        sm, om = _SINGLE.search(meta.title), _OBSERVANCE.search(meta.title)
        if sm and om:
            # groups: 1=day 2=month 3=year 4=classification phrase
            cat = {"regular holiday": REGULAR, "special (non-working) day": SPECIAL_NON_WORKING,
                   "special (working) day": SPECIAL_WORKING}[sm.group(4).lower()]
            wd = re.search(rf"DECLARING\s+({_WEEKDAY_RE})", meta.title, re.I)
            rows.append(Row(
                name=om.group(1).title().replace("Eid'L", "Eid'l"),
                year=int(sm.group(3)), month=MONTHS.index(sm.group(2).capitalize()) + 1,
                day=int(sm.group(1)), category=cat,
                weekday_hint=wd.group(1).capitalize() if wd else None, raw=meta.title))
    return Extracted(meta=meta, rows=rows, recitals=recitals)


def recital_families(recitals: list[str], d: date) -> set[str]:
    """Which classification families do the recitals attach to this exact date?"""
    pat = re.compile(rf"\b0?{d.day}\s+{MONTHS[d.month - 1]}\s+{d.year}\b", re.I)
    fams: set[str] = set()
    for r in recitals:
        if not pat.search(r):
            continue
        low = r.lower()
        if "special working day" in low or "special (working) day" in low:
            fams.add("WORKING")
        if "special (non-working)" in low or "special non-working" in low:
            fams.add("NONWORKING")
        if "regular holiday" in low:
            fams.add("REGULAR")
    return fams


def check_row(row: Row, recitals: list[str]) -> list[str]:
    """Problems that must be resolved by a human before the row can be released."""
    problems: list[str] = []
    try:
        d = row.as_date()
    except ValueError:
        return [f"invalid calendar date {row.year}-{row.month:02d}-{row.day:02d}"]
    if row.weekday_hint and WEEKDAYS[d.weekday()] != row.weekday_hint:
        problems.append(f"weekday mismatch: document says {row.weekday_hint}, calendar says {WEEKDAYS[d.weekday()]}")
    if row.rule_hint:
        m = re.match(rf"Last ({_WEEKDAY_RE}) of ({_MONTH_RE})", row.rule_hint)
        wd_i, same_next = WEEKDAYS.index(m.group(1)), d.toordinal() + 7
        if d.weekday() != wd_i or date.fromordinal(same_next).month == d.month:
            problems.append(f"'{row.rule_hint}' does not match {d.isoformat()}")
    fams = recital_families(recitals, d)
    if fams and FAMILY[row.category] not in fams:
        problems.append(
            f"classification conflict: table places it under {row.category}, but the recitals "
            f"describe {d.isoformat()} as {'/'.join(sorted(fams)).lower()}")
    return problems
