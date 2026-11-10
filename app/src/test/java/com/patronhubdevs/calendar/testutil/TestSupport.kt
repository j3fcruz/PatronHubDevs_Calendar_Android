package com.patronhubdevs.calendar.testutil

import com.patronhubdevs.calendar.core.common.IdGenerator
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.calendar.DEFAULT_CALENDAR_ID
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventDayMapper
import com.patronhubdevs.calendar.domain.events.EventRepository
import com.patronhubdevs.calendar.domain.events.EventTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

val MANILA: ZoneId = ZoneId.of("Asia/Manila")

class FixedTimeProvider(
    private var instant: Instant = Instant.parse("2026-11-09T02:00:00Z"),
    private val zoneId: ZoneId = MANILA,
) : TimeProvider {
    override fun now(): Instant = instant
    override fun zone(): ZoneId = zoneId
    fun set(newInstant: Instant) { instant = newInstant }
}

class SequentialIds(private val prefix: String = "id") : IdGenerator {
    private var n = 0
    override fun newId(): String = "$prefix-${++n}"
}

class FakeEventRepository : EventRepository {
    val store = MutableStateFlow<Map<String, Event>>(emptyMap())

    override fun observeEventsInRange(range: DateRange, zone: ZoneId): Flow<List<Event>> =
        store.map { all ->
            all.values.filter { EventDayMapper.coveredDates(it, zone).intersect(range) != null }
        }

    override suspend fun getEvent(id: String): Event? = store.value[id]
    override suspend fun upsert(event: Event) { store.value = store.value + (event.id to event) }
    override suspend fun delete(id: String) { store.value = store.value - id }
}

fun allDay(id: String, start: LocalDate, end: LocalDate = start, title: String = id) = Event(
    id = id, calendarId = DEFAULT_CALENDAR_ID, title = title, description = null, location = null,
    colorArgb = null, time = EventTime.AllDay(start, end),
    createdAt = Instant.EPOCH, updatedAt = Instant.EPOCH,
)

fun timed(id: String, start: String, end: String, zone: ZoneId = MANILA, title: String = id) = Event(
    id = id, calendarId = DEFAULT_CALENDAR_ID, title = title, description = null, location = null,
    colorArgb = null, time = EventTime.Timed(Instant.parse(start), Instant.parse(end), zone),
    createdAt = Instant.EPOCH, updatedAt = Instant.EPOCH,
)
