import re

_VERSION = re.compile(r"^(\d{4})\.(\d{1,4})$")


def parse_version(v: str) -> tuple:
    m = _VERSION.match(v or "")
    if not m:
        raise ValueError(f"invalid dataset version {v!r}; expected YYYY.N")
    return int(m.group(1)), int(m.group(2))


def is_newer(candidate: str, current: str | None) -> bool:
    return current is None or parse_version(candidate) > parse_version(current)
