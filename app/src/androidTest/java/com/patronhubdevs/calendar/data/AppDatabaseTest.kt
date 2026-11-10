package com.patronhubdevs.calendar.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patronhubdevs.calendar.data.local.AppDatabase
import com.patronhubdevs.calendar.data.local.entity.CalendarEntity
import com.patronhubdevs.calendar.data.repository.EventRepositoryImpl
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Instrumented tests: run on a device/emulator with `./gradlew connectedDebugAndroidTest`. */
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: EventRepositoryImpl
    private val manila = ZoneId.of("Asia/Manila")
    private val calId = "cal-test"

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repo = EventRepositoryImpl(db.eventDao())
        runBlocking {
            db.calendarDao().upsert(CalendarEntity(calId, "Test", 0xFF0000FF.toInt(), false, true, Instant.EPOCH, Instant.EPOCH))
        }
    }

    @After fun tearDown() = db.close()

    private fun allDay(id: String, s: LocalDate, e: LocalDate = s) = Event(
        id, calId, id, null, null, null, EventTime.AllDay(s, e), Instant.EPOCH, Instant.EPOCH,
    )

    private fun timed(id: String, start: String, end: String) = Event(
        id, calId, id, null, null, null, EventTime.Timed(Instant.parse(start), Instant.parse(end), manila),
        Instant.EPOCH, Instant.EPOCH,
    )

    @Test fun allThirteenTablesExist() {
        val names = mutableSetOf<String>()
        db.openHelper.readableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'android_%' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'room_%'",
        ).use { c -> while (c.moveToNext()) names += c.getString(0) }
        val expected = setOf(
            "calendars", "events", "event_recurrences", "reminders", "tasks", "notes", "holidays",
            "holiday_areas", "geographic_areas", "holiday_sources", "sync_state",
            "holiday_change_history", "user_preferences",
        )
        assertEquals(expected, names)
    }

    @Test fun eventsPersistAndRoundTrip() = runBlocking {
        val e = timed("t1", "2026-11-09T01:00:00Z", "2026-11-09T02:00:00Z")
        repo.upsert(e)
        assertEquals(e, repo.getEvent("t1"))
    }

    @Test fun rangeQueryFindsAllDayAndTimedAndRespectsBounds() = runBlocking {
        repo.upsert(allDay("trip", LocalDate.of(2026, 11, 8), LocalDate.of(2026, 11, 10)))
        repo.upsert(timed("meet", "2026-11-09T01:00:00Z", "2026-11-09T02:00:00Z"))
        repo.upsert(allDay("later", LocalDate.of(2026, 12, 25)))
        val found = repo.observeEventsInRange(DateRange(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 9)), manila).first()
        assertEquals(setOf("trip", "meet"), found.map { it.id }.toSet())
    }

    @Test fun timedEventNearManilaMidnightBelongsToManilaDay() = runBlocking {
        // 2026-11-09T16:30Z is 2026-11-10 00:30 in Manila.
        repo.upsert(timed("late", "2026-11-09T16:30:00Z", "2026-11-09T17:00:00Z"))
        val nov9 = repo.observeEventsInRange(DateRange(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 9)), manila).first()
        val nov10 = repo.observeEventsInRange(DateRange(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 10)), manila).first()
        assertTrue(nov9.isEmpty())
        assertEquals(1, nov10.size)
    }

    @Test fun deleteRemovesEvent() = runBlocking {
        repo.upsert(allDay("x", LocalDate.of(2026, 11, 9)))
        repo.delete("x")
        assertNull(repo.getEvent("x"))
    }

    @Test fun deletingCalendarCascadesToEvents() = runBlocking {
        repo.upsert(allDay("x", LocalDate.of(2026, 11, 9)))
        db.openHelper.writableDatabase.execSQL("DELETE FROM calendars WHERE id = '$calId'")
        assertNull(repo.getEvent("x"))
    }

    @Test fun upsertUpdatesExistingRow() = runBlocking {
        repo.upsert(allDay("x", LocalDate.of(2026, 11, 9)))
        repo.upsert(allDay("x", LocalDate.of(2026, 11, 9)).copy(title = "Renamed"))
        assertEquals("Renamed", repo.getEvent("x")?.title)
        assertNotNull(repo.getEvent("x"))
    }
}
