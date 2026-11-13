package com.patronhubdevs.calendar.widget.month

import com.patronhubdevs.calendar.domain.calendar.CalendarBounds
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.calendar.MonthGridGenerator
import com.patronhubdevs.calendar.domain.calendar.WeekCalculator
import com.patronhubdevs.calendar.feature.common.DateFormatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

data class WidgetDay(
    val date: LocalDate,
    val label: String,
    val isInMonth: Boolean,
    val isToday: Boolean,
    val hasEvents: Boolean,
)

data class MonthWidgetModel(
    val month: YearMonth,
    val title: String,
    val weekdayLabels: List<String>,
    val weeks: List<List<WidgetDay>>,
    /** True when [month] is the month containing today (no browse offset applied). */
    val isCurrentMonth: Boolean,
)

/** Pure builder, kept free of Glance/Android types so it can be unit tested. */
object MonthWidgetModelFactory {
    const val MAX_OFFSET = 600

    fun clampOffset(offset: Int): Int = offset.coerceIn(-MAX_OFFSET, MAX_OFFSET)

    /**
     * A browsed month only lasts for the day it was chosen on: once the date changes the widget returns to the
     * current month, so it can never keep showing a stale month after midnight.
     */
    fun effectiveOffset(storedAnchor: String?, storedOffset: Int, today: LocalDate): Int =
        if (storedAnchor == today.toString()) clampOffset(storedOffset) else 0

    fun monthFor(today: LocalDate, offset: Int): YearMonth =
        CalendarBounds.coerce(YearMonth.from(today).plusMonths(clampOffset(offset).toLong()))

    /** Dates the widget grid spans for [month]; use it to load events. */
    fun gridRange(month: YearMonth, today: LocalDate, firstDayOfWeek: DayOfWeek): DateRange =
        MonthGridGenerator.generate(month, today, firstDayOfWeek, fixedSixWeeks = false).dateRange

    fun build(
        month: YearMonth,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek,
        datesWithEvents: Set<LocalDate>,
        locale: Locale,
    ): MonthWidgetModel {
        val grid = MonthGridGenerator.generate(month, today, firstDayOfWeek, fixedSixWeeks = false)
        return MonthWidgetModel(
            month = month,
            title = DateFormatters.monthTitle(month, locale),
            weekdayLabels = WeekCalculator.orderedDays(firstDayOfWeek).map { DateFormatters.weekdayNarrow(it, locale) },
            weeks = grid.weeks.map { week ->
                week.map { d ->
                    WidgetDay(
                        date = d.date,
                        label = d.date.dayOfMonth.toString(),
                        isInMonth = d.isInCurrentMonth,
                        isToday = d.isToday,
                        hasEvents = d.date in datesWithEvents,
                    )
                }
            },
            isCurrentMonth = month == YearMonth.from(today),
        )
    }
}
