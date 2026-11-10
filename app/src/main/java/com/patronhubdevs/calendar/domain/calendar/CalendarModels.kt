package com.patronhubdevs.calendar.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** Identifier of the always-present local calendar. Seeded by the database on creation. */
const val DEFAULT_CALENDAR_ID = "local-default"

data class CalendarDay(
    val date: LocalDate,
    val isInCurrentMonth: Boolean,
    val isToday: Boolean,
)

data class MonthGrid(
    val month: YearMonth,
    val firstDayOfWeek: DayOfWeek,
    val weeks: List<List<CalendarDay>>,
) {
    val days: List<CalendarDay> get() = weeks.flatten()
    val firstDate: LocalDate get() = weeks.first().first().date
    val lastDate: LocalDate get() = weeks.last().last().date
    val dateRange: DateRange get() = DateRange(firstDate, lastDate)
}
