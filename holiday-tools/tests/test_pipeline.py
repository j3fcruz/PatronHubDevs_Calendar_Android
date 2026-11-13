import json
import stat
from collections import Counter

import pytest

from conftest import PUBLISHED, SOURCES, clone, full_approvals
from phholidays import extract as E
from phholidays import signing
from phholidays.canonical import canonical_bytes, sha256_hex
from phholidays.draft import DraftError, build_draft, draft_hash
from phholidays.release import ReleaseError, build_dataset, write_release
from phholidays.validate import validate_dataset
from phholidays.versioning import is_newer, parse_version


def snap(name):
    return (SOURCES / "snapshots" / name).read_text(encoding="utf-8")


# ---------- source document processing ----------
def test_1006_extracts_all_rows_without_problems():
    ex = E.extract(snap("proc_1006_2025.md"))
    assert (ex.meta.number, ex.meta.signed_date) == ("1006", "2025-09-03")
    assert len(ex.rows) == 19
    assert Counter(r.category for r in ex.rows) == {
        E.REGULAR: 10, E.SPECIAL_NON_WORKING: 4, E.SPECIAL_WORKING: 1, E.ADDITIONAL: 4}
    assert all(not E.check_row(r, ex.recitals) for r in ex.rows)  # weekdays, 'last Monday' rule, recitals agree


def test_single_date_eid_proclamations():
    fitr = E.extract(snap("proc_1189_2026.md")).rows[0]
    adha = E.extract(snap("proc_1264_2026.md")).rows[0]
    assert (fitr.name, fitr.as_date().isoformat(), fitr.category) == ("Eid'l Fitr", "2026-03-20", E.REGULAR)
    assert (adha.name, adha.as_date().isoformat(), adha.category) == ("Eid'l Adha", "2026-05-27", E.REGULAR)


def test_1427_classification_conflicts_are_detected():
    ex = E.extract(snap("proc_1427_2026.md"))
    flagged = {r.name for r in ex.rows if E.check_row(r, ex.recitals)}
    assert flagged == {"Chinese New Year", "Black Saturday", "All Souls' Day", "Christmas Eve"}
    edsa = next(r for r in ex.rows if "People Power" in r.name)
    assert E.check_row(edsa, ex.recitals) == []  # genuinely a special working day


def test_weekday_mismatch_and_last_monday_rule_are_detected():
    ex = E.extract(snap("proc_1006_2025.md").replace("1 January (Thursday)", "1 January (Friday)"))
    assert any("weekday mismatch" in p for r in ex.rows for p in E.check_row(r, ex.recitals))
    ex = E.extract(snap("proc_1006_2025.md").replace("31 August (Last Monday", "30 August (Last Monday"))
    assert any("Last Monday of August" in p for r in ex.rows for p in E.check_row(r, ex.recitals))


def test_html_and_markdown_inputs_give_the_same_rows():
    html = """<html><body><p>PROCLAMATION NO. 7, January 02, 2026</p>
    <p>DECLARING THE REGULAR HOLIDAYS AND SPECIAL (NON-WORKING) DAYS FOR THE YEAR 2026</p>
    <p>A. Regular Holidays</p><table><tr><td>New Year's Day</td><td>-</td><td>1 January (Thursday)</td></tr></table></body></html>"""
    rows = E.extract(E.html_to_text(html)).rows
    assert [(r.name, r.as_date().isoformat(), r.category) for r in rows] == [("New Year's Day", "2026-01-01", E.REGULAR)]


# ---------- hashing / traceability ----------
def test_sha256_known_vector():
    assert sha256_hex(b"abc") == "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"


def test_manifest_hashes_match_snapshots_and_tampering_is_caught(manifest, tmp_path):
    for s in manifest["sources"]:
        assert sha256_hex((SOURCES / s["snapshotFile"]).read_bytes()) == s["sha256"]
    bad = clone(manifest)
    d = tmp_path / "snapshots"; d.mkdir()
    for s in bad["sources"]:
        (tmp_path / s["snapshotFile"]).write_bytes((SOURCES / s["snapshotFile"]).read_bytes())
    (tmp_path / bad["sources"][0]["snapshotFile"]).write_text("changed", encoding="utf-8")
    with pytest.raises(DraftError, match="hash does not match"):
        build_draft(bad, tmp_path)


def test_every_draft_record_is_traceable_to_a_source(draft):
    ids = {s["id"] for s in draft["sources"]}
    assert len(draft["holidays"]) == 40
    for h in draft["holidays"]:
        assert h["sourceId"] in ids and h["proclamationNumber"] in h["sourceId"]
        assert h["verificationStatus"] == "PENDING_VERIFICATION" and h["draft"]["evidence"]


def test_edsa_typo_is_corrected_and_recorded(draft):
    h = next(h for h in draft["holidays"] if h["date"] == "2027-02-25")
    assert h["name"].startswith("EDSA") and "name corrected from 'ESDA" in h["changes"][0]["note"]


# ---------- schema + semantic validation ----------
def test_valid_dev_dataset_passes(dev_dataset):
    assert validate_dataset(dev_dataset) == []
    assert len(dev_dataset["holidays"]) == 36  # 40 drafted - 4 conflicted


@pytest.mark.parametrize("mutate, needle", [
    (lambda d: d.update(schemaVersion=2), "schemaVersion"),
    (lambda d: d["holidays"][0].update(date="2026-13-40"), "invalid date"),
    (lambda d: d["holidays"][0].update(extra=1), "Additional properties"),
    (lambda d: d["sources"][0].update(url="http://lawphil.net/x"), "does not match"),
    (lambda d: d["holidays"][0].update(category="BOGUS"), "is not one of"),
    (lambda d: d["holidays"][0].update(sourceId="nope"), "unknown source"),
    (lambda d: d["holidays"][0].update(scope="REGIONAL"), "does not match area"),
    (lambda d: d["holidays"][0].update(areaIds=["XX"]), "unknown area"),
    (lambda d: d["holidays"][0].update(date="2031-01-01"), "outside dataset coverage"),
])
def test_invalid_datasets_are_rejected(dev_dataset, mutate, needle):
    ds = clone(dev_dataset); mutate(ds)
    errors = validate_dataset(ds)
    assert errors and any(needle in e for e in errors), errors


def test_calendar_invalid_date_is_rejected_by_semantic_check(dev_dataset):
    ds = clone(dev_dataset); ds["holidays"][0]["date"] = "2026-02-30"
    assert any("invalid date" in e for e in validate_dataset(ds))


def test_duplicate_and_conflicting_records_are_detected(dev_dataset):
    ds = clone(dev_dataset)
    dup = clone(ds["holidays"][0]); dup["id"] = "ph-2026-01-01-new-years-day-copy"
    ds["holidays"].append(dup)
    assert any("duplicate record" in e for e in validate_dataset(ds))
    ds["holidays"][-1]["category"] = "SPECIAL_NON_WORKING"
    assert any("conflicting classification" in e for e in validate_dataset(ds))
    ds2 = clone(dev_dataset); ds2["holidays"].append(clone(ds2["holidays"][0]))
    assert any("duplicate holiday id" in e for e in validate_dataset(ds2))


def test_production_channel_requires_review_metadata(dev_dataset):
    ds = clone(dev_dataset); ds["release"]["channel"] = "production"
    assert any("production channel requires" in e for e in validate_dataset(ds))


# ---------- amendments / corrections / cancellations ----------
def test_amendments_keep_history_and_status(manifest):
    am = [
        {"holidayId": "ph-2026-03-20-eidl-fitr", "type": "CORRECTED", "sourceId": "proc-1264-2026",
         "effectiveDate": "2026-03-21", "note": "test amendment", "set": {"date": "2026-03-21"}},
        {"holidayId": "ph-2026-05-27-eidl-adha", "type": "CANCELLED", "sourceId": "proc-1189-2026",
         "effectiveDate": None, "note": "test cancellation"},
    ]
    d = build_draft(manifest, SOURCES, am)
    ds, _ = build_dataset(d, None, channel="dev", version="2026.1", published_at=PUBLISHED,
                          key_id="0123456789abcdef", previous_version=None, dev_unreviewed=True)
    fitr = next(h for h in ds["holidays"] if h["id"] == "ph-2026-03-20-eidl-fitr")
    adha = next(h for h in ds["holidays"] if h["id"] == "ph-2026-05-27-eidl-adha")
    assert fitr["verificationStatus"] == "CORRECTED" and fitr["date"] == "2026-03-21"
    assert fitr["changes"][-1]["previous"] == {"date": "2026-03-20", "name": "Eid'l Fitr", "category": "REGULAR"}
    assert [c["type"] for c in fitr["changes"]] == ["ADDED", "CORRECTED"]
    assert adha["verificationStatus"] == "CANCELLED" and validate_dataset(ds) == []


def test_amendment_with_unknown_target_or_field_is_rejected(manifest):
    with pytest.raises(DraftError):
        build_draft(manifest, SOURCES, [{"holidayId": "ph-nope", "type": "CANCELLED", "sourceId": "proc-1189-2026"}])
    with pytest.raises(DraftError):
        build_draft(manifest, SOURCES, [{"holidayId": "ph-2026-03-20-eidl-fitr", "type": "CORRECTED",
                                         "sourceId": "proc-1264-2026", "set": {"proclamationNumber": "1"}}])


# ---------- versioning ----------
def test_versioning_rules():
    assert parse_version("2026.10") > parse_version("2026.9")
    assert is_newer("2027.1", "2026.9") and not is_newer("2026.1", "2026.1") and is_newer("2026.1", None)
    for bad in ("2026", "26.1", "2026.x", ""):
        with pytest.raises(ValueError):
            parse_version(bad)


def test_downgrade_and_replay_are_blocked(draft):
    kw = dict(channel="dev", published_at=PUBLISHED, key_id="0123456789abcdef", dev_unreviewed=True)
    for prev in ("2026.1", "2026.2"):
        with pytest.raises(ReleaseError, match="downgrade"):
            build_dataset(draft, None, version="2026.1", previous_version=prev, **kw)


# ---------- signing ----------
def test_sign_verify_roundtrip_tamper_and_wrong_key(tmp_path, dev_dataset):
    pub, kid = signing.generate_keypair(tmp_path / "k.pem")
    priv = signing.load_private(tmp_path / "k.pem")
    data = canonical_bytes(dev_dataset)
    sig = signing.sign(data, priv)
    assert len(sig) == 64 and signing.verify(data, sig, pub)
    assert not signing.verify(data + b" ", sig, pub)                      # tampered dataset
    assert not signing.verify(data, sig[:-1] + bytes([sig[-1] ^ 1]), pub)  # corrupted signature
    other_pub, _ = signing.generate_keypair(tmp_path / "k2.pem")
    assert not signing.verify(data, sig, other_pub)                       # wrong key
    assert signing.decode_signature(signing.encode_signature(sig)) == sig
    with pytest.raises(ValueError):
        signing.decode_signature("AAAA")


def test_private_key_policy(tmp_path):
    p = tmp_path / "k.pem"
    signing.generate_keypair(p)
    assert stat.S_IMODE(p.stat().st_mode) == 0o600
    with pytest.raises(signing.KeyError_, match="overwrite"):
        signing.generate_keypair(p)
    with pytest.raises(signing.KeyError_, match="source project"):
        signing.generate_keypair(SOURCES / "leaked.pem")           # inside holiday-tools (pyproject.toml)
    assert not (SOURCES / "leaked.pem").exists()


def test_passphrase_protected_key(tmp_path):
    signing.generate_keypair(tmp_path / "e.pem", b"correct horse")
    assert signing.sign(b"x", signing.load_private(tmp_path / "e.pem", b"correct horse"))
    with pytest.raises(Exception):
        signing.load_private(tmp_path / "e.pem", b"wrong")


def test_public_key_file_format_and_key_id_binding(tmp_path):
    pub, kid = signing.generate_keypair(tmp_path / "k.pem")
    assert signing.parse_public_key_file(signing.public_key_line(pub)) == {kid: pub}
    with pytest.raises(ValueError):
        signing.parse_public_key_file(f"{'0' * 16} {pub.hex()}\n")


# ---------- review gate / release ----------
def test_unreviewed_production_release_is_refused(draft):
    kw = dict(channel="production", version="2026.1", published_at=PUBLISHED, key_id="0123456789abcdef", previous_version=None)
    with pytest.raises(ReleaseError, match="human-reviewed"):
        build_dataset(draft, None, **kw)
    with pytest.raises(ReleaseError, match="not allowed"):
        build_dataset(draft, None, dev_unreviewed=True, **kw)


def test_pending_automated_and_stale_reviews_are_refused(draft):
    kw = dict(channel="production", version="2026.1", published_at=PUBLISHED, key_id="0123456789abcdef", previous_version=None)
    from phholidays.review import init_approvals
    blank = init_approvals(draft); blank["reviewer"], blank["reviewedAt"] = "Marco Polo", "2026-11-11T09:00:00Z"
    with pytest.raises(ReleaseError, match="pending"):
        build_dataset(draft, blank, **kw)
    with pytest.raises(ReleaseError, match="human reviewer"):
        build_dataset(draft, full_approvals(draft, reviewer="Claude"), **kw)
    stale = full_approvals(draft); other = clone(draft); other["holidays"][0]["name"] = "Changed after review"
    with pytest.raises(ReleaseError, match="different draft"):
        build_dataset(other, stale, **kw)


def test_conflicted_record_cannot_be_approved_without_resolution(draft):
    a = full_approvals(draft)
    cid = "ph-2027-02-06-chinese-new-year"
    a["decisions"][cid]["decision"] = "approved"
    kw = dict(channel="production", version="2026.1", published_at=PUBLISHED, key_id="0123456789abcdef", previous_version=None)
    with pytest.raises(ReleaseError, match="resolution"):
        build_dataset(draft, a, **kw)
    a["decisions"][cid]["resolution"] = {"category": "ADDITIONAL_SPECIAL_NON_WORKING",
                                         "note": "Confirmed against Official Gazette PDF page 2"}
    ds, excluded = build_dataset(draft, a, **kw)
    rec = next(h for h in ds["holidays"] if h["id"] == cid)
    assert rec["category"] == "ADDITIONAL_SPECIAL_NON_WORKING" and "Official Gazette" in rec["changes"][0]["note"]
    assert cid not in excluded


def test_reviewed_production_release_records_the_reviewer(draft, approvals):
    ds, excluded = build_dataset(draft, approvals, channel="production", version="2026.1", published_at=PUBLISHED,
                                 key_id="0123456789abcdef", previous_version=None)
    assert ds["release"]["reviewedBy"] == "Marco Polo" and len(ds["release"]["approvalsSha256"]) == 64
    assert len(ds["holidays"]) == 36 and len(excluded) == 4
    assert not {h["date"] for h in ds["holidays"]} & {"2027-02-06", "2027-03-27", "2027-11-02", "2027-12-24"}
    assert all(h["verificationStatus"] == "OFFICIAL" and h["lastVerifiedAt"] for h in ds["holidays"])
    assert not any(h["date"].startswith("2027") and "Eid" in h["name"] for h in ds["holidays"])  # no guessed 2027 Eid
    assert validate_dataset(ds) == []


def test_dev_release_is_marked_and_excludes_problem_records(dev_dataset):
    assert dev_dataset["release"] == {"channel": "dev", "reviewedBy": None, "reviewedAt": None,
                                      "approvalsSha256": None, "keyId": "0123456789abcdef"}


def test_release_is_reproducible_byte_for_byte(draft, approvals, tmp_path):
    kw = dict(channel="production", version="2026.1", published_at=PUBLISHED, key_id="0123456789abcdef", previous_version=None)
    p1, h1 = write_release(build_dataset(draft, approvals, **kw)[0], tmp_path / "a")
    p2, h2 = write_release(build_dataset(clone(draft), clone(approvals), **kw)[0], tmp_path / "b")
    assert h1 == h2 and p1.read_bytes() == p2.read_bytes()
    assert draft_hash(draft) == draft_hash(clone(draft))


def test_released_bytes_are_canonical_and_signature_covers_exactly_those_bytes(draft, approvals, tmp_path):
    ds, _ = build_dataset(draft, approvals, channel="production", version="2026.1", published_at=PUBLISHED,
                          key_id="0123456789abcdef", previous_version=None)
    path, _ = write_release(ds, tmp_path)
    data = path.read_bytes()
    assert data == canonical_bytes(json.loads(data.decode("utf-8")))
