package com.patronhubdevs.calendar.domain.events

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Editable form state for an event, expressed in wall-clock values. */
data class EventDraft(
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val colorArgb: Int? = null,
    val isAllDay: Boolean = false,
    val startDate: LocalDate,
    val startTime: LocalTime,
    val endDate: LocalDate,
    val endTime: LocalTime,
    val zone: ZoneId,
) {
    fun toEventTime(): EventTime =
        if (isAllDay) {
            EventTime.AllDay(startDate, endDate)
        } else {
            EventTime.Timed(
                start = LocalDateTime.of(startDate, startTime).atZone(zone).toInstant(),
                end = LocalDateTime.of(endDate, endTime).atZone(zone).toInstant(),
                zone = zone,
            )
        }

    /** Moves the start and shifts the end so the event keeps its duration. */
    fun withStart(newDate: LocalDate, newTime: LocalTime): EventDraft {
        val oldStart = LocalDateTime.of(startDate, startTime)
        val oldEnd = LocalDateTime.of(endDate, endTime)
        val newStart = LocalDateTime.of(newDate, newTime)
        return if (isAllDay) {
            val days = ChronoUnit.DAYS.between(startDate, endDate)
            copy(startDate = newDate, endDate = newDate.plusDays(days))
        } else {
            val newEnd = newStart.plus(Duration.between(oldStart, oldEnd))
            copy(
                startDate = newStart.toLocalDate(), startTime = newStart.toLocalTime(),
                endDate = newEnd.toLocalDate(), endTime = newEnd.toLocalTime(),
            )
        }
    }

    companion object {
        val DEFAULT_START: LocalTime = LocalTime.of(9, 0)
        val DEFAULT_END: LocalTime = LocalTime.of(10, 0)

        fun forNewEvent(date: LocalDate, zone: ZoneId): EventDraft = EventDraft(
            startDate = date, startTime = DEFAULT_START,
            endDate = date, endTime = DEFAULT_END,
            zone = zone,
        )
    }
}

fun Event.toDraft(): EventDraft = when (val t = time) {
    is EventTime.AllDay -> EventDraft(
        title = title, description = description.orEmpty(), location = location.orEmpty(),
        colorArgb = colorArgb, isAllDay = true,
        startDate = t.startDate, startTime = EventDraft.DEFAULT_START,
        endDate = t.endDate, endTime = EventDraft.DEFAULT_END,
        zone = com.patronhubdevs.calendar.core.datetime.DateTimeDefaults.DEFAULT_ZONE,
    )
    is EventTime.Timed -> {
        val s = t.start.atZone(t.zone)
        val e = t.end.atZone(t.zone)
        EventDraft(
            title = title, description = description.orEmpty(), location = location.orEmpty(),
            colorArgb = colorArgb, isAllDay = false,
            startDate = s.toLocalDate(), startTime = s.toLocalTime().truncatedTo(ChronoUnit.MINUTES),
            endDate = e.toLocalDate(), endTime = e.toLocalTime().truncatedTo(ChronoUnit.MINUTES),
            zone = t.zone,
        )
    }
}
