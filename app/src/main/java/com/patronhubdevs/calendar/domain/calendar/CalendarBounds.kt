package com.patronhubdevs.calendar.domain.calendar

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Navigable window of the calendar and the mapping between months and pager pages. */
object CalendarBounds {
    val MIN_MONTH: YearMonth = YearMonth.of(1970, 1)
    val MAX_MONTH: YearMonth = YearMonth.of(2100, 12)
    val PAGE_COUNT: Int = ChronoUnit.MONTHS.between(MIN_MONTH, MAX_MONTH).toInt() + 1

    fun coerce(month: YearMonth): YearMonth = when {
        month.isBefore(MIN_MONTH) -> MIN_MONTH
        month.isAfter(MAX_MONTH) -> MAX_MONTH
        else -> month
    }

    fun coerce(date: LocalDate): LocalDate {
        val min = MIN_MONTH.atDay(1)
        val max = MAX_MONTH.atEndOfMonth()
        return when {
            date.isBefore(min) -> min
            date.isAfter(max) -> max
            else -> date
        }
    }

    fun monthToPage(month: YearMonth): Int =
        ChronoUnit.MONTHS.between(MIN_MONTH, coerce(month)).toInt()

    fun pageToMonth(page: Int): YearMonth = MIN_MONTH.plusMonths(page.coerceIn(0, PAGE_COUNT - 1).toLong())
}
