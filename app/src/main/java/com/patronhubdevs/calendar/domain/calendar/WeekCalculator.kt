package com.patronhubdevs.calendar.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate

object WeekCalculator {
    fun startOfWeek(date: LocalDate, firstDayOfWeek: DayOfWeek): LocalDate {
        val back = Math.floorMod(date.dayOfWeek.value - firstDayOfWeek.value, 7)
        return date.minusDays(back.toLong())
    }

    fun weekRange(date: LocalDate, firstDayOfWeek: DayOfWeek): DateRange {
        val start = startOfWeek(date, firstDayOfWeek)
        return DateRange(start, start.plusDays(6))
    }

    fun datesOfWeek(date: LocalDate, firstDayOfWeek: DayOfWeek): List<LocalDate> =
        weekRange(date, firstDayOfWeek).dates()

    /** Weekday order for column headers, e.g. SUN..SAT or MON..SUN. */
    fun orderedDays(firstDayOfWeek: DayOfWeek): List<DayOfWeek> =
        (0 until 7).map { firstDayOfWeek.plus(it.toLong()) }
}
