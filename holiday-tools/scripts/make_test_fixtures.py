"""Generates signed fixtures for the Android unit tests (valid and deliberately broken datasets).

A throwaway key is created in a temp directory and destroyed afterwards, so no private key is
ever stored. Fixture-only records are labelled [FIXTURE] and live only in app/src/test/resources.

    python scripts/make_test_fixtures.py ../app/src/test/resources/holiday
"""
import copy
import json
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT))

from phholidays import signing  # noqa: E402
from phholidays.canonical import canonical_bytes  # noqa: E402
from phholidays.draft import build_draft  # noqa: E402
from phholidays.release import build_dataset  # noqa: E402
from phholidays.review import init_approvals  # noqa: E402
from phholidays.sources import load_manifest  # noqa: E402

PUBLISHED = "2026-11-10T03:10:00Z"


def main(out: Path) -> None:
    out.mkdir(parents=True, exist_ok=True)
    manifest = load_manifest(ROOT / "sources" / "manifest.json")
    draft = build_draft(manifest, ROOT / "sources", generated_at="2026-11-10T03:08:00Z")
    approvals = init_approvals(draft)
    approvals["reviewer"], approvals["reviewedAt"] = "Fixture Reviewer", "2026-11-11T09:00:00Z"
    for h in draft["holidays"]:
        d = approvals["decisions"][h["id"]]
        d["decision"], d["reason"] = ("excluded", "fixture: conflict") if h["draft"]["problems"] else ("approved", None)

    with tempfile.TemporaryDirectory() as tmp:
        keyfile = Path(tmp) / "fixture.pem"
        pub, kid = signing.generate_keypair(keyfile)
        priv = signing.load_private(keyfile)

        def emit(name, ds, sign_with=priv, tamper=False):
            data = canonical_bytes(ds)
            sig = signing.sign(data, sign_with)
            (out / f"{name}.json").write_bytes(data + (b" " if tamper else b""))
            (out / f"{name}.sig").write_text(signing.encode_signature(sig), encoding="ascii")

        kw = dict(published_at=PUBLISHED, key_id=kid)
        prod, _ = build_dataset(draft, approvals, channel="production", version="2026.1", previous_version=None, **kw)
        dev, _ = build_dataset(draft, None, channel="dev", version="2026.1", previous_version=None, dev_unreviewed=True, **kw)
        emit("valid_production", prod)
        emit("valid_dev", dev)
        emit("tampered", prod, tamper=True)  # signature is over the untampered bytes
        from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey
        other = Ed25519PrivateKey.generate()
        emit("wrong_key", prod, sign_with=other)

        def mutated(fn, version=None):
            ds = copy.deepcopy(prod)
            fn(ds)
            if version:
                ds["dataset"]["version"] = version
            return ds

        emit("unsupported_schema", mutated(lambda d: d.update(schemaVersion=2)))
        emit("invalid_date", mutated(lambda d: d["holidays"][0].update(date="2026-02-30")))
        emit("duplicate_id", mutated(lambda d: d["holidays"].append(copy.deepcopy(d["holidays"][0]))))
        emit("unknown_source", mutated(lambda d: d["holidays"][0].update(sourceId="proc-0-0000")))
        emit("non_national_in_national", mutated(lambda d: d["holidays"][0].update(areaIds=["PH", "PH-FIXTURE"])))

        def add_regional(d):
            d["areas"].append({"id": "PH-FIXTURE", "scope": "REGIONAL", "name": "[FIXTURE] Test Region",
                               "filipinoName": None, "parentId": "PH"})
            d["sources"].append({**d["sources"][0], "id": "proc-99999-2026", "number": "99999",
                                 "title": "[FIXTURE] not a real proclamation"})
            d["holidays"].append({
                "id": "ph-2026-06-15-fixture-regional-day", "date": "2026-06-15", "name": "[FIXTURE] Regional Day",
                "filipinoName": None, "category": "SPECIAL_NON_WORKING", "scope": "REGIONAL", "areaIds": ["PH-FIXTURE"],
                "proclamationNumber": "99999", "sourceId": "proc-99999-2026", "verificationStatus": "OFFICIAL",
                "lastVerifiedAt": d["sources"][0]["retrievedAt"],
                "changes": [{"type": "ADDED", "sourceId": "proc-99999-2026", "effectiveDate": None, "previous": None, "note": None}]})
        emit("valid_regional", mutated(add_regional, version="2026.3"))

        def amend(d):
            by = {h["id"]: h for h in d["holidays"]}
            fitr, adha = by["ph-2026-03-20-eidl-fitr"], by["ph-2026-05-27-eidl-adha"]
            fitr["changes"].append({"type": "CORRECTED", "sourceId": "proc-1264-2026", "effectiveDate": "2026-03-21",
                                    "previous": {"date": fitr["date"], "name": fitr["name"], "category": fitr["category"]},
                                    "note": "[FIXTURE] amendment"})
            fitr["date"], fitr["verificationStatus"] = "2026-03-21", "CORRECTED"
            adha["changes"].append({"type": "CANCELLED", "sourceId": "proc-1189-2026", "effectiveDate": None,
                                    "previous": {"date": adha["date"], "name": adha["name"], "category": adha["category"]},
                                    "note": "[FIXTURE] cancellation"})
            adha["verificationStatus"] = "CANCELLED"
        emit("valid_amended_2026_2", mutated(amend, version="2026.2"))
        (out / "public_key.txt").write_text(signing.public_key_line(pub), encoding="utf-8")
    print(f"fixtures written to {out} (throwaway key destroyed)")


if __name__ == "__main__":
    main(Path(sys.argv[1]))
