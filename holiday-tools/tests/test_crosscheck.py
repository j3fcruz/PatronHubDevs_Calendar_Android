import pytest

from conftest import SOURCES, clone
from phholidays import crosscheck as X
from phholidays.draft import build_draft

CAL = {"response": {"holidays": [
    {"name": "New Year's Day", "date": {"iso": "2026-01-01"}, "type": ["National holiday"]},
    {"name": "Eid al-Fitr", "date": {"iso": "2026-03-21T00:00:00+08:00"}, "type": ["National holiday"]},   # 1 day off the proclamation
    {"name": "Valentine's Day", "date": {"iso": "2026-02-14"}, "type": ["Observance"]},
]}}


def test_parsers_handle_both_provider_shapes_and_garbage():
    assert [h.date for h in X.parse_calendarific(CAL)] == ["2026-01-01", "2026-03-21", "2026-02-14"]
    nager = [{"date": "2026-06-12", "localName": "Araw ng Kalayaan", "name": "Independence Day", "types": ["Public"]}]
    assert X.parse_nager(nager)[0].name == "Independence Day"
    assert X.parse_calendarific({}) == [] and X.parse_nager({"error": 1}) == [] and X.parse_nager(None) == []


def test_compare_reports_discrepancies_without_touching_the_dataset(dev_dataset):
    before = clone(dev_dataset)
    rep = X.compare(dev_dataset, X.parse_calendarific(CAL), 2026, "calendarific")
    assert dev_dataset == before                                    # report only
    assert "2026-01-01" in rep.matched
    assert any(d["date"] == "2026-03-20" for d in rep.only_in_dataset)           # our Eid'l Fitr date
    assert {d["date"] for d in rep.only_in_provider} == {"2026-03-21", "2026-02-14"}
    assert rep.provider_returned_data and "NOT official" in rep.as_dict()["note"]


def test_name_differences_and_cancelled_and_regional_records_are_handled(dev_dataset):
    ds = clone(dev_dataset)
    ds["holidays"][0]["name"] = "Totally Different"
    rep = X.compare(ds, X.parse_calendarific(CAL), 2026, "calendarific")
    assert rep.name_differences and rep.name_differences[0]["date"] == ds["holidays"][0]["date"]
    ds2 = clone(dev_dataset)
    for h in ds2["holidays"]:
        if h["date"] == "2026-01-01":
            h["verificationStatus"] = "CANCELLED"
    assert "2026-01-01" not in X.compare(ds2, X.parse_calendarific(CAL), 2026, "calendarific").matched


def test_empty_provider_response_is_reported_as_no_coverage(dev_dataset):
    rep = X.compare(dev_dataset, [], 2026, "nager")
    assert not rep.provider_returned_data and rep.matched == []


def test_urls_keys_and_hosts_are_locked_down():
    with pytest.raises(X.CrosscheckError, match="CALENDARIFIC_API_KEY"):
        X.build_url("calendarific", 2027, None)
    assert X.build_url("nager", 2027).startswith("https://date.nager.at/")
    url = X.build_url("calendarific", 2027, "k e y")
    assert url.startswith("https://calendarific.com/api/v2/holidays?") and "country=PH" in url and "k%20e%20y" in url
    with pytest.raises(X.CrosscheckError):
        X.fetch_json("nager", "http://date.nager.at/api", lambda u: {})
    with pytest.raises(X.CrosscheckError):
        X.fetch_json("nager", "https://evil.example.com/api", lambda u: {})


def test_run_uses_injected_http_and_never_echoes_the_key(dev_dataset):
    seen = []
    rep = X.run("calendarific", dev_dataset, 2026, http_get=lambda u: seen.append(u) or CAL, env={"CALENDARIFIC_API_KEY": "SECRET123"})
    assert rep.provider == "calendarific" and "SECRET123" not in str(rep.as_dict()) and seen


def test_draft_only_limits_the_sources(manifest):
    d = build_draft(manifest, SOURCES, only={"proc-1189-2026"})
    assert [h["name"] for h in d["holidays"]] == ["Eid'l Fitr"] and [s["id"] for s in d["sources"]] == ["proc-1189-2026"]
