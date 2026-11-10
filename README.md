# PatronHubDevs Calendar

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

## About screen
Top-bar menu (Calendar, Agenda) -> About: app name, version/build (from `BuildConfig`), publisher PatronHubDevs IT Services, website link, privacy summary, license, open-source notices. Edit text in `res/values/strings.xml`. The in-app license text is `res/raw/license.txt`; keep it identical to the root `LICENSE`. Update the privacy line when network sync is added.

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
