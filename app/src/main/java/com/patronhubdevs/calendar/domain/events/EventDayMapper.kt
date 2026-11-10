package com.patronhubdevs.calendar.domain.events

import com.patronhubdevs.calendar.domain.calendar.DateRange
import java.time.LocalDate
import java.time.ZoneId

/** Maps events onto the calendar dates they occupy in a given display zone. */
object EventDayMapper {

    /** Orders a day's events: all-day first, then by start time, then title, then id. */
    val DAY_ORDER: Comparator<Event> = compareBy<Event>(
        { if (it.time is EventTime.AllDay) 0 else 1 },
        { (it.time as? EventTime.Timed)?.start?.toEpochMilli() ?: 0L },
        { it.title.lowercase() },
        { it.id },
    )

    /**
     * Dates the event occupies. A timed event ending exactly at midnight does not occupy the
     * following day; a zero-length timed event occupies the day it starts on.
     */
    fun coveredDates(event: Event, displayZone: ZoneId): DateRange = when (val t = event.time) {
        is EventTime.AllDay -> DateRange(t.startDate, t.endDate)
        is EventTime.Timed -> {
            val first = t.start.atZone(displayZone).toLocalDate()
            val last = if (t.end.isAfter(t.start)) {
                t.end.minusNanos(1).atZone(displayZone).toLocalDate()
            } else {
                first
            }
            DateRange(first, last)
        }
    }

    fun groupByDate(
        events: List<Event>,
        range: DateRange,
        displayZone: ZoneId,
    ): Map<LocalDate, List<Event>> {
        val out = HashMap<LocalDate, MutableList<Event>>()
        for (event in events) {
            val visible = coveredDates(event, displayZone).intersect(range) ?: continue
            for (date in visible.dates()) out.getOrPut(date) { ArrayList() }.add(event)
        }
        return out.mapValues { (_, list) -> list.sortedWith(DAY_ORDER) }
    }
}
