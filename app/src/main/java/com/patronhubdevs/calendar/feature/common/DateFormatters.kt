package com.patronhubdevs.calendar.feature.common

import com.patronhubdevs.calendar.domain.calendar.DateRange
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/** Locale-aware formatting. All functions are pure so they can be unit tested. */
object DateFormatters {
    fun monthTitle(month: YearMonth, locale: Locale): String =
        month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)).replaceFirstChar { it.titlecase(locale) }

    fun weekdayShort(day: DayOfWeek, locale: Locale): String = day.getDisplayName(TextStyle.SHORT, locale)

    fun weekdayNarrow(day: DayOfWeek, locale: Locale): String = day.getDisplayName(TextStyle.NARROW, locale)

    fun fullDate(date: LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))

    fun mediumDate(date: LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))

    fun shortMonthDay(date: LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("MMM d", locale))

    fun weekRangeTitle(range: DateRange, locale: Locale): String {
        val sameYear = range.start.year == range.endInclusive.year
        val start = if (sameYear) shortMonthDay(range.start, locale)
        else range.start.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        val end = range.endInclusive.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        return "$start – $end"
    }

    fun time(time: LocalTime, locale: Locale): String =
        time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))

    fun time(instant: Instant, zone: ZoneId, locale: Locale): String = time(instant.atZone(zone).toLocalTime(), locale)

    fun hourLabel(hour: Int, locale: Locale): String = time(LocalTime.of(hour % 24, 0), locale)

    fun dayOfMonth(date: LocalDate): String = date.dayOfMonth.toString()
}
