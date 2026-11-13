package com.patronhubdevs.calendar.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patronhubdevs.calendar.core.datetime.SystemTimeProvider
import com.patronhubdevs.calendar.data.holidays.HolidayImporter
import com.patronhubdevs.calendar.data.holidays.ImportResult
import com.patronhubdevs.calendar.data.local.AppDatabase
import com.patronhubdevs.calendar.data.local.dao.HolidayDao
import com.patronhubdevs.calendar.data.local.entity.CalendarEntity
import com.patronhubdevs.calendar.data.repository.EventRepositoryImpl
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventTime
import java.time.Instant
import java.time.LocalDate
import com.patronhubdevs.calendar.domain.holidays.Channel
import com.patronhubdevs.calendar.domain.holidays.DatasetVerifier
import com.patronhubdevs.calendar.domain.holidays.TrustedDataset
import com.patronhubdevs.calendar.domain.holidays.TrustedKeys
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests (device/emulator): `./gradlew connectedDebugAndroidTest`.
 * Uses the signed fixtures in app/src/test/resources/holiday, shared through the androidTest resources dir.
 */
@RunWith(AndroidJUnit4::class)
class HolidayImporterTest {
    private lateinit var db: AppDatabase
    private lateinit var importer: HolidayImporter
    private lateinit var dao: HolidayDao

    private fun bytes(name: String) = javaClass.getResourceAsStream("/holiday/$name")!!.use { it.readBytes() }
    private fun trusted(name: String): TrustedDataset {
        val keys = TrustedKeys.parse(String(bytes("public_key.txt")))
        return DatasetVerifier(keys, setOf(Channel.PRODUCTION)).verify(bytes("$name.json"), String(bytes("$name.sig")))
    }

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        importer = HolidayImporter(db, SystemTimeProvider())
        dao = db.holidayDao()
    }

    @After fun tearDown() = db.close()

    @Test fun validDatasetIsImportedWithSourcesAreasAndHistory() = runBlocking {
        val result = importer.import(trusted("valid_production"))
        assertEquals(ImportResult.Imported("2026.1", added = 36, changed = 0, historyEntries = 36), result)
        assertEquals(36, dao.getAllHolidays().size)
        assertEquals(4, dao.observeAllSources().first().size)
        assertTrue(dao.observeAllSources().first().all { it.sha256 != null && it.url!!.startsWith("https://") })
        assertTrue(dao.getAllHolidays().all { it.sourceId != null })
        assertEquals("2026.1", db.syncStateDao().get(HolidayImporter.FEED_ID)?.datasetVersion)
    }

    @Test fun reimportingTheSameVersionChangesNothing() = runBlocking {
        importer.import(trusted("valid_production"))
        assertEquals(ImportResult.AlreadyCurrent("2026.1"), importer.import(trusted("valid_production")))
        assertEquals(36, dao.getHistoryRows().size)
    }

    @Test fun amendmentIsAppliedAndHistoryIsPreserved() = runBlocking {
        importer.import(trusted("valid_production"))
        val result = importer.import(trusted("valid_amended_2026_2")) as ImportResult.Imported
        assertEquals(2, result.changed)
        assertEquals(38, dao.getHistoryRows().size) // 36 original + CORRECTED + CANCELLED
        val fitr = dao.getAllHolidays().single { it.id == "ph-2026-03-20-eidl-fitr" }
        assertEquals("2026-03-21", fitr.date.toString())
        assertTrue(dao.observeHistory(fitr.id).first().any { it.changeType == "CORRECTED" && it.previousJson!!.contains("2026-03-20") })
    }

    @Test fun downgradeIsRejectedAndDataIsUntouched() = runBlocking {
        importer.import(trusted("valid_amended_2026_2"))
        val before = dao.getAllHolidays()
        val result = importer.import(trusted("valid_production")) // 2026.1 < installed 2026.2
        assertTrue(result is ImportResult.Rejected)
        assertEquals(before, dao.getAllHolidays())
    }

    @Test fun failedImportRollsBackAndKeepsThePreviousTrustedDataset() = runBlocking {
        importer.import(trusted("valid_production"))
        val holidaysBefore = dao.getAllHolidays()
        val historyBefore = dao.getHistoryRows().size

        // Craft a newer dataset whose LAST holiday violates a foreign key, so the failure happens mid-import.
        val good = trusted("valid_production").dataset
        val broken = good.copy(
            meta = good.meta.copy(version = "2026.9"),
            holidays = good.holidays.map { it.copy(name = it.name + " (changed)") }.dropLast(1) +
                good.holidays.last().copy(sourceId = "does-not-exist"),
        )
        val result = importer.import(TrustedDataset(broken, "0".repeat(64), good.release.keyId))

        assertTrue(result is ImportResult.Rejected)
        assertEquals(holidaysBefore, dao.getAllHolidays())              // no partial rename survived
        assertEquals(historyBefore, dao.getHistoryRows().size)          // no partial history survived
        assertEquals("2026.1", db.syncStateDao().get(HolidayImporter.FEED_ID)?.datasetVersion)
    }

    @Test fun regionalHolidayIsStoredWithItsAreaLink() = runBlocking {
        importer.import(trusted("valid_regional"))
        val regional = dao.getAllHolidays().single { it.id == "ph-2026-06-15-fixture-regional-day" }
        assertEquals("REGIONAL", regional.scope.name)
        val links = dao.observeAllHolidayAreas().first().filter { it.holidayId == regional.id }
        assertEquals(listOf("PH-FIXTURE"), links.map { it.areaId })
        assertTrue(dao.observeAreas().first().any { it.id == "PH-FIXTURE" && it.parentId == "PH" })
    }

    @Test fun importsNeverTouchPersonalEventsAndTheirCalendar() = runBlocking {
        db.calendarDao().upsert(CalendarEntity("cal-x", "Mine", 0xFF0000FF.toInt(), false, true, Instant.EPOCH, Instant.EPOCH))
        val events = EventRepositoryImpl(db.eventDao())
        val mine = Event("evt-1", "cal-x", "Dentist", "bring card", "Makati", null,
            EventTime.AllDay(LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 20)), Instant.EPOCH, Instant.EPOCH)
        events.upsert(mine)

        importer.import(trusted("valid_production"))
        importer.import(trusted("valid_amended_2026_2"))   // includes a corrected Eid date on the same day as the event
        // A failed import must not disturb them either.
        val good = trusted("valid_production").dataset
        importer.import(com.patronhubdevs.calendar.domain.holidays.TrustedDataset(
            good.copy(meta = good.meta.copy(version = "2026.9"), holidays = good.holidays.dropLast(1) + good.holidays.last().copy(sourceId = "nope")),
            "0".repeat(64), good.release.keyId))

        assertEquals(mine, events.getEvent("evt-1"))
        assertEquals(1, db.calendarDao().observeAll().first().count { it.id == "cal-x" })
    }
}
