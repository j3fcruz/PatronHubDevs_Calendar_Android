# Calendar

Offline-first native Android calendar. Kotlin, Jetpack Compose, Material 3, MVVM + Clean Architecture, Hilt, Room.
Package `com.patronhubdevs.calendar` · min SDK 26 · default timezone `Asia/Manila` · no account, ads, analytics or permissions.

**Status: Phases 1–2 (foundation + calendar engine).** Holidays, reminders, tasks, notes, sync, widgets, localization and backup are later phases.

## What works in this phase
- Month (swipeable pager), week and day (time grid with overlap lanes), agenda views; responsive month layout (side-by-side on wide screens).
- Event create / edit / delete, all-day and timed, color, location, description, validation.
- Room schema for all 13 planned tables, DAOs, converters, migration policy.
- Time model: `LocalDate` for all-day events, `Instant` + `ZoneId` for timed events.

## Month widget (Jetpack Glance)
Long-press the home screen -> Widgets -> "Month calendar" (4x4, resizable). Shows the month grid, today highlighted, a dot under days that have events, and < / > buttons to browse months. Tapping the title jumps back to the current month (or opens the app when already there); tapping a day opens the app's Calendar. It reads only the local database (no network), refreshes after events are saved or deleted, on date/time/timezone change, and hourly. The grid model is pure and unit tested (`widget/month/MonthWidgetModel.kt`); the Glance rendering is not.
Limitations: rounded corners and the today circle need Android 12+ (square on older); tapping a day does not yet pre-select that date in the app; the browse offset persists until reset.

## Philippine holidays (Phase 3)
Holiday data is not scraped at runtime. `holiday-tools/` (Python) turns primary-source proclamations into a draft, a human reviews it, and the release is canonical JSON signed with Ed25519. The app embeds only the public key, verifies the signature over the exact bytes (pure-Kotlin verifier, no dependency), rejects bad schema/dates/duplicates/unknown sources/downgrades, and imports in one Room transaction (a failure leaves the previous dataset intact). The Holidays tab lists holidays with year, category and region filters; each detail shows classification, coverage, proclamation number, verification status, source link, document hash and change history. See `holiday-tools/README.md` for the build, review, signing, key-backup and rotation procedures.
Debug builds bundle a DEV-channel dataset (unreviewed, banner shown). Release builds accept only production datasets: put your reviewed release in `app/src/main/assets/holidays/` (`dataset.json`, `dataset.sig`, `public_key.txt`).
Database is now schema v2 (migration 1->2 adds nullable columns only).

## Holiday sync, calendar integration (Phase 4)
* **Calendar:** month cells show a bar per holiday category (filled = day off, hollow = special WORKING day or not yet confirmed) and day numbers of days off turn red; the selected-day list shows holidays (name, category, tap for source-backed details) above your own events; week/day views list holidays in the all-day strip; a chip row filters categories (Regular, Special non-working, Special working, Eid'l Fitr, Eid'l Adha, Local, Provisional). Holidays and personal events live in separate tables and are never mixed.
* **Display categories are derived** from the signed legal classification (Eid by its proclamation name, Local by scope, Provisional by status), so verified data is never rewritten.
* **Background sync:** WorkManager checks at start when data is older than 7 days, then every 7 days (daily while this year's Eid or next year's proclamation is missing), plus a manual refresh button. Conditional requests (ETag), HTTPS only, signature + schema + date + duplicate + downgrade checks, one Room transaction. Offline or refused downloads never remove cached data.
* **Configuration:** set `holidayDatasetBaseUrl` (https, no key) in `gradle.properties` or with `-P`. Empty = sync off, bundled data only. Calendarific/Nager keys are used only by the Python cross-check tool, never by the app.
* **Network use:** the app now declares INTERNET to download signed holiday data; no personal data is sent.
* Filipino (`values-fil`) covers navigation and holiday labels (draft wording; have a native speaker review). Filipino holiday names appear only when the dataset carries a verified one.

## Release integrity and wrapper hardening
`gradle/wrapper/gradle-wrapper.properties` pins `distributionSha256Sum` for gradle-8.11.1-bin.zip (value from gradle.org/release-checksums). Release signing comes from `PH_KEYSTORE_*` environment variables; `./gradlew releaseIntegrityManifest` writes the SHA-256 manifest of the signed APK and `tools/release_integrity/verify_apk.py` checks an APK against it. About shows the installed APK and certificate hashes, labelled as not verified by the app. See `tools/release_integrity/README.md`.

## Law-fixed holidays for every year
`domain/holidays/StatutoryHolidays.kt` generates the Philippine holidays that are fixed by law (New Year's Day, Maundy Thursday and Good Friday from the date of Easter, Araw ng Kagitingan, Labor Day, Independence Day, Ninoy Aquino Day, National Heroes Day = last Monday of August, All Saints' Day, Bonifacio Day, Dec 8, Christmas Day, Rizal Day, Dec 31) from last year to five years ahead. They are provisional (status pending, "Provisional" chip, "Legal basis" instead of a proclamation, no source) and the signed dataset always wins: a nationwide signed record with the same date or name suppresses the generated one, cancelled or not. Eid'l Fitr, Eid'l Adha, Chinese New Year, Black Saturday, All Souls' Day, Christmas Eve and special working days are never generated because only a proclamation fixes them. Sync scheduling reads `observeSignedHolidays()` so generated rows never hide a missing yearly proclamation. The government can still move a law-fixed date by proclamation; the signed annual release in `holiday-tools` stays the source of truth.

## About screen
Top-bar menu (Calendar, Agenda, Holidays) -> Settings -> About, following the PatronHubDevs Android About standard v1.1. Sections: application (name, version, build, publisher, package ID, build type), device (Android version), technology (Room version generated from the version catalog, SQLite version read from the device; no LibVLC because the app does not use it), What's New, Official Website (https://patronhubdevs.com), privacy, license, open-source notices, and the copyright line with the current year read at runtime. All values come from `BuildConfig`, Android APIs or `feature/about/AboutInfo.kt`; the About screen needs no network.
* **Release notes:** add an entry to `feature/about/Changelog.kt` for every new `versionName`. Only the installed version's notes are shown; a unit test fails if the current version has none.
* **Product website:** none is assigned to this app yet, so the "Official Product Website" entry is hidden. Set `PatronHubIdentity.PRODUCT_WEBSITE_URL` (https) once one is assigned and verified.
* In-app license text is `res/raw/license.txt`; keep it identical to the root `LICENSE`. Update the privacy line when network use changes.

## License
Proprietary, all rights reserved (see `LICENSE`). Third-party components: `THIRD_PARTY_NOTICES.md`.

## Not in this phase
Holiday data (none bundled, none faked), reminders/recurrence expansion, tasks/notes UI, WorkManager sync, agenda and today widgets, Filipino strings, backup/restore, encryption beyond Android file-based encryption. Settings, Tasks and Holidays destinations are not in the nav bar yet.

## Architecture (single `:app` module, package-level layers)
```
core/      datetime (TimeProvider, Asia/Manila default), common (IdGenerator), designsystem (theme, palette)
domain/    calendar (month grid, week math, bounds, time-grid layout), events (models, draft, validator,
           day mapper, repository interface, use cases), holidays (enums only)
data/      local (Room: entities, DAOs, converters, migrations), repository (mapper + EventRepositoryImpl)
feature/   calendar, agenda, events (editor), common
navigation/ NavHost, routes, shared scaffold      di/  Hilt modules
```
`domain/` has no Android or DI dependency. The UI never touches Room; ViewModels expose `StateFlow` state; Room is the source of truth.

## Build and test
Prerequisites: Android Studio (current stable), JDK 17+, Android SDK 35.
```
./gradlew clean test            # unit tests (Windows: gradlew.bat)
./gradlew assembleDebug         # app/build/outputs/apk/debug/
./gradlew connectedDebugAndroidTest   # instrumented DB tests (device/emulator)
```
Version catalog: `gradle/libs.versions.toml`. If sync reports a missing/incompatible version, adjust it there (AGP/Gradle/Kotlin/KSP must stay aligned; KSP version = Kotlin version + KSP suffix).
Room writes `app/schemas/<db>/1.json` on first build. Commit it; migration tests need it.

## Database
Tables: calendars, events, event_recurrences, reminders, tasks, notes, holidays, holiday_areas, geographic_areas, holiday_sources, sync_state, holiday_change_history, user_preferences. Foreign keys on, no destructive migration (see `data/local/Migrations.kt`). Dates stored as ISO text, instants as epoch millis, zones as region ids. A default "Personal" calendar is seeded at creation.

## Privacy
No network access, no permissions, `allowBackup=false`. Room is not encrypted at the database level; data relies on Android file-based encryption.

## Known limitations
No "now" line in time grid; week start fixed to Sunday; English strings only; "today" refreshes on resume, not at midnight while foregrounded.
