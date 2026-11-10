package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.core.datetime.DateTimeDefaults
import com.patronhubdevs.calendar.domain.calendar.DEFAULT_CALENDAR_ID
import com.patronhubdevs.calendar.domain.events.DeleteEventUseCase
import com.patronhubdevs.calendar.domain.events.EventDraft
import com.patronhubdevs.calendar.domain.events.EventError
import com.patronhubdevs.calendar.domain.events.EventTime
import com.patronhubdevs.calendar.domain.events.EventValidator
import com.patronhubdevs.calendar.domain.events.SaveEventResult
import com.patronhubdevs.calendar.domain.events.SaveEventUseCase
import com.patronhubdevs.calendar.domain.events.toDraft
import com.patronhubdevs.calendar.testutil.FakeEventRepository
import com.patronhubdevs.calendar.testutil.FixedTimeProvider
import com.patronhubdevs.calendar.testutil.MANILA
import com.patronhubdevs.calendar.testutil.SequentialIds
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class EventDraftAndUseCaseTest {
    private val nov9 = LocalDate.of(2026, 11, 9)
    private fun draft(title: String = "Standup") = EventDraft.forNewEvent(nov9, MANILA).copy(title = title)

    @Test fun `default zone is asia manila`() {
        assertEquals("Asia/Manila", DateTimeDefaults.DEFAULT_ZONE.id)
    }

    @Test fun `timed draft converts manila wall clock to the right instant`() {
        val t = draft().toEventTime() as EventTime.Timed
        assertEquals(Instant.parse("2026-11-09T01:00:00Z"), t.start) // 09:00 +08:00
        assertEquals(Instant.parse("2026-11-09T02:00:00Z"), t.end)
        assertEquals(MANILA, t.zone)
    }

    @Test fun `all-day draft keeps plain dates`() {
        val t = draft().copy(isAllDay = true, endDate = nov9.plusDays(2)).toEventTime()
        assertEquals(EventTime.AllDay(nov9, nov9.plusDays(2)), t)
    }

    @Test fun `validator reports blank title and inverted times`() {
        val bad = draft(title = "   ").copy(endTime = LocalTime.of(8, 0))
        assertEquals(setOf(EventError.TITLE_BLANK, EventError.END_BEFORE_START), EventValidator.validate(bad))
    }

    @Test fun `validator enforces length limits and accepts equal start and end`() {
        assertTrue(EventError.TITLE_TOO_LONG in EventValidator.validate(draft("x".repeat(201))))
        assertTrue(EventError.DESCRIPTION_TOO_LONG in EventValidator.validate(draft().copy(description = "x".repeat(5001))))
        assertTrue(EventError.LOCATION_TOO_LONG in EventValidator.validate(draft().copy(location = "x".repeat(301))))
        assertTrue(EventValidator.validate(draft().copy(endTime = LocalTime.of(9, 0))).isEmpty())
    }

    @Test fun `all-day end before start is invalid`() {
        val bad = draft().copy(isAllDay = true, endDate = nov9.minusDays(1))
        assertEquals(setOf(EventError.END_BEFORE_START), EventValidator.validate(bad))
    }

    @Test fun `changing start shifts end and preserves duration`() {
        val moved = draft().withStart(nov9.plusDays(1), LocalTime.of(23, 30))
        assertEquals(nov9.plusDays(1), moved.startDate)
        assertEquals(LocalTime.of(23, 30), moved.startTime)
        assertEquals(nov9.plusDays(2), moved.endDate) // 1h later crosses midnight
        assertEquals(LocalTime.of(0, 30), moved.endTime)
    }

    @Test fun `all-day start change preserves day span`() {
        val d = draft().copy(isAllDay = true, endDate = nov9.plusDays(2))
        val moved = d.withStart(nov9.plusDays(5), d.startTime)
        assertEquals(nov9.plusDays(5), moved.startDate)
        assertEquals(nov9.plusDays(7), moved.endDate)
    }

    @Test fun `save creates event with trimmed fields and default calendar`() = runBlocking {
        val repo = FakeEventRepository()
        val uc = SaveEventUseCase(repo, FixedTimeProvider(), SequentialIds("evt"))
        val result = uc(draft("  Standup  ").copy(description = "  ", location = " Makati "))
        assertEquals(SaveEventResult.Success("evt-1"), result)
        val saved = repo.getEvent("evt-1")!!
        assertEquals("Standup", saved.title)
        assertNull(saved.description)
        assertEquals("Makati", saved.location)
        assertEquals(DEFAULT_CALENDAR_ID, saved.calendarId)
        assertEquals(Instant.parse("2026-11-09T02:00:00Z"), saved.createdAt)
    }

    @Test fun `save with invalid draft writes nothing`() = runBlocking {
        val repo = FakeEventRepository()
        val uc = SaveEventUseCase(repo, FixedTimeProvider(), SequentialIds())
        val result = uc(draft(""))
        assertEquals(SaveEventResult.Invalid(setOf(EventError.TITLE_BLANK)), result)
        assertTrue(repo.store.value.isEmpty())
    }

    @Test fun `editing keeps id and createdAt but bumps updatedAt`() = runBlocking {
        val repo = FakeEventRepository()
        val clock = FixedTimeProvider(Instant.parse("2026-11-09T02:00:00Z"))
        val uc = SaveEventUseCase(repo, clock, SequentialIds("evt"))
        uc(draft("Original"))
        clock.set(Instant.parse("2026-11-10T02:00:00Z"))
        val result = uc(draft("Renamed"), existingId = "evt-1")
        assertEquals(SaveEventResult.Success("evt-1"), result)
        val saved = repo.getEvent("evt-1")!!
        assertEquals("Renamed", saved.title)
        assertEquals(Instant.parse("2026-11-09T02:00:00Z"), saved.createdAt)
        assertEquals(Instant.parse("2026-11-10T02:00:00Z"), saved.updatedAt)
        assertEquals(1, repo.store.value.size)
    }

    @Test fun `editing a missing event reports not found`() = runBlocking {
        val uc = SaveEventUseCase(FakeEventRepository(), FixedTimeProvider(), SequentialIds())
        assertEquals(SaveEventResult.NotFound, uc(draft(), existingId = "nope"))
    }

    @Test fun `delete removes the event`() = runBlocking {
        val repo = FakeEventRepository()
        SaveEventUseCase(repo, FixedTimeProvider(), SequentialIds("evt"))(draft())
        DeleteEventUseCase(repo)("evt-1")
        assertNull(repo.getEvent("evt-1"))
    }

    @Test fun `event to draft round trips timed events in their own zone`() = runBlocking {
        val repo = FakeEventRepository()
        SaveEventUseCase(repo, FixedTimeProvider(), SequentialIds("evt"))(draft("Roundtrip"))
        val original = draft("Roundtrip")
        val back = repo.getEvent("evt-1")!!.toDraft()
        assertEquals(original, back)
    }

    @Test fun `event to draft round trips all-day events`() = runBlocking {
        val repo = FakeEventRepository()
        val src = draft("Holiday party").copy(isAllDay = true, endDate = nov9.plusDays(1))
        SaveEventUseCase(repo, FixedTimeProvider(), SequentialIds("evt"))(src)
        val back = repo.getEvent("evt-1")!!.toDraft()
        assertEquals(src.startDate, back.startDate)
        assertEquals(src.endDate, back.endDate)
        assertTrue(back.isAllDay)
    }
}
