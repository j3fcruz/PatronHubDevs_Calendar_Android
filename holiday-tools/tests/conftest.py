import copy
import json
import sys
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT))

from phholidays.draft import build_draft  # noqa: E402
from phholidays.sources import load_manifest  # noqa: E402

SOURCES = ROOT / "sources"
PUBLISHED = "2026-11-10T03:10:00Z"
REVIEWED = "2026-11-11T09:00:00Z"


@pytest.fixture(scope="session")
def manifest():
    return load_manifest(SOURCES / "manifest.json")


@pytest.fixture()
def draft(manifest):
    return build_draft(manifest, SOURCES, generated_at="2026-11-10T03:08:00Z")


def full_approvals(draft_obj, reviewer="Marco Polo"):
    """What a human reviewer would produce: approve clean records, resolve/exclude the conflicted ones."""
    from phholidays.review import init_approvals
    a = init_approvals(draft_obj)
    a["reviewer"], a["reviewedAt"] = reviewer, REVIEWED
    for h in draft_obj["holidays"]:
        d = a["decisions"][h["id"]]
        if h["draft"]["problems"]:
            d["decision"], d["reason"] = "excluded", "classification conflict in Lawphil copy; awaiting Official Gazette PDF"
        else:
            d["decision"] = "approved"
    return a


@pytest.fixture()
def approvals(draft):
    return full_approvals(draft)


@pytest.fixture()
def dev_dataset(draft):
    from phholidays.release import build_dataset
    ds, _ = build_dataset(draft, None, channel="dev", version="2026.1", published_at=PUBLISHED,
                          key_id="0123456789abcdef", previous_version=None, dev_unreviewed=True)
    return ds


def clone(x):
    return copy.deepcopy(x)
