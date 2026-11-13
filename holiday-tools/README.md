# holiday-tools: PatronHubDevs Philippine holiday dataset pipeline

```
SOURCE DOCUMENTS -> EXTRACTION -> DRAFT JSON -> HUMAN REVIEW -> VALIDATION -> ED25519 SIGNING -> RELEASED DATASET -> ANDROID VERIFICATION -> TRANSACTIONAL IMPORT
```
Production datasets are produced **only** by `release --channel production`, which refuses to run without a human-completed review file bound to the exact draft.

## Setup
```
cd holiday-tools
python -m venv .venv && .venv\Scripts\activate      # Windows   (Linux/macOS: source .venv/bin/activate)
pip install cryptography jsonschema pytest
python -m pytest -q                                   # run the test suite
```

## 1. Collect evidence
Only HTTPS and these hosts are accepted: lawphil.net, officialgazette.gov.ph, pco.gov.ph, elibrary.judiciary.gov.ph.
```
python -m phholidays fetch  --url https://lawphil.net/executive/proc/proc2026/proc_1427_2026.html
python -m phholidays ingest --url <url> --file <saved file>     # offline alternative
```
`fetch` stores the raw bytes under `sources/raw/` and records their SHA-256 in `sources/manifest.json`. A URL is not proof of authenticity: compare the stored document with the Official Gazette PDF/PCO copy yourself.

## 2. Draft
```
python -m phholidays draft
```
Extracts every holiday row, cross-checks each date against the weekday printed in the document, the "last Monday of ..." rules and the recitals, and lists problems. Nothing here is publishable.

## 3. Human review (mandatory)
```
python -m phholidays review-init          # writes review/approvals.json, everything "pending"
```
Edit `review/approvals.json`: set `reviewer` (your real name) and `reviewedAt` (UTC, `2026-11-11T09:00:00Z`), then for **every** record set `decision` to `approved` or `excluded` (with a `reason`). A record that lists problems can only be approved with a `resolution` (`note`, and `category` for classification conflicts) that cites your evidence. The file embeds the draft hash: if the draft changes, review again. Names such as "claude", "bot", "automated" are rejected.

## 4. Keys (once)
```
python -m phholidays keygen --private-key C:\secure\phholidays_signing.pem --public-key-out public_key.txt
```
* The private key must live **outside** any project directory (the tool refuses otherwise) and is written with mode 0600. Set `PH_KEY_PASSPHRASE` to encrypt it.
* **Backup:** keep two encrypted offline copies (e.g. two USB drives in separate places) plus the passphrase in a password manager. Losing the key means shipping a new app build with a new public key.
* **Never** commit it, email it, or put it in the Android project. The app only ever contains `public_key.txt`.
* **Rotation:** generate a new key, append its line to `app/src/main/assets/holidays/public_key.txt` (the app accepts several), ship an app update, wait until old installs have updated, then sign new releases with the new key and drop the old line in a later update. If a key is compromised, remove it from the next app build immediately.

## 5. Release
```
python -m phholidays release --channel production --version 2026.2 --sign-key C:\secure\phholidays_signing.pem --out-dir ..\app\src\main\assets\holidays
python -m phholidays verify --dataset ..\app\src\main\assets\holidays\dataset.json --sig ..\app\src\main\assets\holidays\dataset.sig --public-key ..\app\src\main\assets\holidays\public_key.txt
```
Versions are `YYYY.N` and must be higher than the last release on that channel (`releases/index.json`), which blocks replay and downgrade. Commit `dataset.json`, `dataset.sig`, `public_key.txt` and `releases/index.json`.
Builds are reproducible: the same draft, approvals, version and `--published-at` give byte-identical output, and the released file *is* the canonical JSON (sorted keys, no whitespace, UTF-8) that the signature covers.

### Development channel (debug builds only)
`release --channel dev --dev-unreviewed ...` creates an **unreviewed** dataset marked `channel: dev` that records with any problem are excluded from. Release builds of the app refuse it; debug builds accept it and show a warning banner. The bundled debug dataset under `app/src/debug/assets/holidays/` was made this way with a throwaway key whose private half was destroyed; replace it with your own (`keygen` + `release --channel dev`).

## Hosting and annual updates
Host two static files over HTTPS (GitHub Pages, Cloudflare Pages, S3...): `<base>/dataset.json` and `<base>/dataset.sig`, exactly as `release` wrote them. Static hosts send an `ETag`, which the app uses for conditional requests (a `304` costs almost nothing). Point a build at it with `-PholidayDatasetBaseUrl=https://host/ph-holidays` (Gradle property, e.g. in `gradle.properties`; empty = sync disabled). There is deliberately no default URL.

**Annual release (the proclamation usually appears in early September).** `fetch` the new proclamation, `draft`, review, `release` with the next version, upload the two files. Never copy last year's dates: every record comes from that year's document.

**Eid fast path (each Eid is proclaimed separately, days before the date).** Update independently of the annual data:
```
python -m phholidays fetch --url <the new Eid proclamation URL>
python -m phholidays draft --only proc-XXXX-2026        # only the new document
python -m phholidays review-init --force                 # then review as usual
python -m phholidays release --channel production --version 2026.N+1 --sign-key <key> --out-dir <upload dir>
```
Datasets merge additively in the app (nothing is deleted; history is append-only), so an Eid-only release adds just that holiday. The app checks daily (instead of weekly) while this year's Eid'l Fitr/Eid'l Adha is missing, and from August while next year's proclamation is missing.

## Third-party cross-check (discovery only)
```
set CALENDARIFIC_API_KEY=...        # your machine only; never in the app or the repo
python -m phholidays crosscheck --provider calendarific --dataset <dataset.json> --year 2027 --out report.json
python -m phholidays crosscheck --provider nager --dataset <dataset.json> --year 2027
```
Produces a report of dates only the provider has, dates only we have, and name differences. It never edits the dataset: every discrepancy is checked against the proclamation before anything changes. Nager.Date may return nothing for the Philippines; the report says so (`providerReturnedData: false`).

## Amendments, corrections, cancellations
Create `sources/amendments.json` and re-run `draft`:
```json
[{"holidayId": "ph-2026-03-20-eidl-fitr", "type": "CORRECTED", "sourceId": "proc-XXXX-2026",
  "effectiveDate": "2026-03-21", "note": "why", "set": {"date": "2026-03-21"}}]
```
`type` is `CORRECTED` or `CANCELLED`; `set` may change only `date`, `name`, `category`. The previous values are kept in the record's change history, which the app imports append-only.

## Failure policy
Unknown stays unknown: no guessed dates, no placeholder records, no news articles as evidence. Islamic holidays (Eid'l Fitr / Eid'l Adha) exist only once their own proclamation is ingested.
