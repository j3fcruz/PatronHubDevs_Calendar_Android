package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.domain.calendar.CalendarBounds
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.calendar.WeekCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class WeekAndBoundsTest {
    @Test fun `week starts on sunday`() {
        // 2026-11-09 is a Monday.
        assertEquals(LocalDate.of(2026, 11, 8), WeekCalculator.startOfWeek(LocalDate.of(2026, 11, 9), DayOfWeek.SUNDAY))
    }

    @Test fun `week starts on monday and a monday maps to itself`() {
        assertEquals(LocalDate.of(2026, 11, 9), WeekCalculator.startOfWeek(LocalDate.of(2026, 11, 9), DayOfWeek.MONDAY))
        assertEquals(LocalDate.of(2026, 11, 9), WeekCalculator.startOfWeek(LocalDate.of(2026, 11, 15), DayOfWeek.MONDAY))
    }

    @Test fun `week range has seven dates and crosses year end`() {
        val dates = WeekCalculator.datesOfWeek(LocalDate.of(2026, 12, 31), DayOfWeek.MONDAY)
        assertEquals(7, dates.size)
        assertEquals(LocalDate.of(2026, 12, 28), dates.first())
        assertEquals(LocalDate.of(2027, 1, 3), dates.last())
    }

    @Test fun `ordered days rotate from first day`() {
        assertEquals(DayOfWeek.WEDNESDAY, WeekCalculator.orderedDays(DayOfWeek.WEDNESDAY).first())
        assertEquals(DayOfWeek.TUESDAY, WeekCalculator.orderedDays(DayOfWeek.WEDNESDAY).last())
    }

    @Test fun `page and month mapping round trips across the whole window`() {
        var m = CalendarBounds.MIN_MONTH
        while (!m.isAfter(CalendarBounds.MAX_MONTH)) {
            assertEquals(m, CalendarBounds.pageToMonth(CalendarBounds.monthToPage(m)))
            m = m.plusMonths(1)
        }
        assertEquals(0, CalendarBounds.monthToPage(CalendarBounds.MIN_MONTH))
        assertEquals(CalendarBounds.PAGE_COUNT - 1, CalendarBounds.monthToPage(CalendarBounds.MAX_MONTH))
    }

    @Test fun `out of window values are clamped`() {
        assertEquals(CalendarBounds.MIN_MONTH, CalendarBounds.coerce(YearMonth.of(1800, 5)))
        assertEquals(CalendarBounds.MAX_MONTH, CalendarBounds.coerce(YearMonth.of(2500, 5)))
        assertEquals(0, CalendarBounds.monthToPage(YearMonth.of(1900, 1)))
        assertEquals(CalendarBounds.MAX_MONTH.atEndOfMonth(), CalendarBounds.coerce(LocalDate.of(2300, 1, 1)))
    }

    @Test fun `date range intersect contains and dates`() {
        val a = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10))
        val b = DateRange(LocalDate.of(2026, 11, 8), LocalDate.of(2026, 11, 20))
        assertEquals(DateRange(LocalDate.of(2026, 11, 8), LocalDate.of(2026, 11, 10)), a.intersect(b))
        assertNull(a.intersect(DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2))))
        assertTrue(LocalDate.of(2026, 11, 10) in a)
        assertFalse(LocalDate.of(2026, 11, 11) in a)
        assertEquals(10, a.dates().size)
    }

    @Test fun `date range rejects inverted bounds`() {
        var threw = false
        try { DateRange(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 1)) } catch (e: IllegalArgumentException) { threw = true }
        assertTrue(threw)
    }
}
