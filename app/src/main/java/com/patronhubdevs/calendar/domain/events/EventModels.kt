package com.patronhubdevs.calendar.domain.events

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * When an event happens.
 *
 * All-day events are pure calendar dates (no zone, no instants), so they never shift when the
 * timezone changes. Timed events are absolute instants plus the zone they were created in.
 */
sealed interface EventTime {
    /** [endDate] is inclusive. A single-day event has startDate == endDate. */
    data class AllDay(val startDate: LocalDate, val endDate: LocalDate) : EventTime

    /** [end] is exclusive for day-mapping purposes; end >= start. */
    data class Timed(val start: Instant, val end: Instant, val zone: ZoneId) : EventTime
}

data class Event(
    val id: String,
    val calendarId: String,
    val title: String,
    val description: String?,
    val location: String?,
    val colorArgb: Int?,
    val time: EventTime,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val isAllDay: Boolean get() = time is EventTime.AllDay
}
