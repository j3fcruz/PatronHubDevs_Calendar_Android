package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.domain.calendar.MonthGridGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class MonthGridGeneratorTest {
    private val today = LocalDate.of(2026, 11, 9)

    @Test fun `november 2026 sunday start begins on november 1 with six rows`() {
        // 2026-11-01 is a Sunday.
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 11), today, DayOfWeek.SUNDAY)
        assertEquals(6, grid.weeks.size)
        assertEquals(LocalDate.of(2026, 11, 1), grid.firstDate)
        assertEquals(LocalDate.of(2026, 12, 12), grid.lastDate)
        assertTrue(grid.weeks.all { it.size == 7 })
    }

    @Test fun `november 2026 monday start needs six rows because november 30 is a monday`() {
        // Nov 1 is a Sunday, so a Monday-first grid starts Oct 26 and Nov 30 opens a sixth week.
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 11), today, DayOfWeek.MONDAY, fixedSixWeeks = false)
        assertEquals(LocalDate.of(2026, 10, 26), grid.firstDate)
        assertEquals(6, grid.weeks.size)
        assertEquals(LocalDate.of(2026, 12, 6), grid.lastDate)
    }

    @Test fun `compact grid uses five rows when the month fits`() {
        // Sept 2026: Sept 1 is a Tuesday; Sunday-first leading = 2, 2 + 30 = 32 days -> 5 rows.
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 9), today, DayOfWeek.SUNDAY, fixedSixWeeks = false)
        assertEquals(5, grid.weeks.size)
        assertEquals(LocalDate.of(2026, 8, 30), grid.firstDate)
        assertEquals(LocalDate.of(2026, 10, 3), grid.lastDate)
    }

    @Test fun `february 2026 starting on first weekday needs exactly four rows when compact`() {
        // 2026-02-01 is a Sunday and the month has 28 days.
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 2), today, DayOfWeek.SUNDAY, fixedSixWeeks = false)
        assertEquals(4, grid.weeks.size)
        assertEquals(LocalDate.of(2026, 2, 1), grid.firstDate)
        assertEquals(LocalDate.of(2026, 2, 28), grid.lastDate)
        assertTrue(grid.days.all { it.isInCurrentMonth })
    }

    @Test fun `leap february 2028 has 29 in-month days`() {
        val grid = MonthGridGenerator.generate(YearMonth.of(2028, 2), today)
        assertEquals(29, grid.days.count { it.isInCurrentMonth })
        assertTrue(grid.days.any { it.date == LocalDate.of(2028, 2, 29) && it.isInCurrentMonth })
    }

    @Test fun `grid is contiguous with no gaps or duplicates`() {
        for (first in DayOfWeek.values()) {
            for (m in 1..12) {
                val grid = MonthGridGenerator.generate(YearMonth.of(2027, m), today, first)
                val dates = grid.days.map { it.date }
                assertEquals(42, dates.size)
                dates.zipWithNext().forEach { (a, b) -> assertEquals(a.plusDays(1), b) }
                assertEquals(first, dates.first().dayOfWeek)
            }
        }
    }

    @Test fun `exactly the right days are flagged in-month`() {
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 12), today, DayOfWeek.SUNDAY)
        assertEquals(31, grid.days.count { it.isInCurrentMonth })
        assertFalse(grid.days.first { it.date == LocalDate.of(2026, 11, 29) }.isInCurrentMonth)
    }

    @Test fun `today flag appears once and only when visible`() {
        val inMonth = MonthGridGenerator.generate(YearMonth.of(2026, 11), today)
        assertEquals(1, inMonth.days.count { it.isToday })
        assertEquals(today, inMonth.days.single { it.isToday }.date)
        val other = MonthGridGenerator.generate(YearMonth.of(2027, 6), today)
        assertEquals(0, other.days.count { it.isToday })
    }

    @Test fun `today flag is set on a leading out-of-month cell too`() {
        // Grid for December 2026 (Sunday start) begins Nov 29 and so does not include Nov 9,
        // but the grid for November does; check an out-of-month today still flags.
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 12), LocalDate.of(2026, 11, 30))
        val cell = grid.days.single { it.isToday }
        assertFalse(cell.isInCurrentMonth)
    }

    @Test fun `year boundary december to january is handled`() {
        val grid = MonthGridGenerator.generate(YearMonth.of(2026, 12), today, DayOfWeek.MONDAY)
        assertTrue(grid.days.any { it.date == LocalDate.of(2027, 1, 1) && !it.isInCurrentMonth })
    }

    @Test fun `range with neighbours spans previous and next grids`() {
        val range = MonthGridGenerator.rangeWithNeighbours(YearMonth.of(2026, 11), DayOfWeek.SUNDAY)
        val prev = MonthGridGenerator.generate(YearMonth.of(2026, 10), today, DayOfWeek.SUNDAY)
        val next = MonthGridGenerator.generate(YearMonth.of(2026, 12), today, DayOfWeek.SUNDAY)
        assertEquals(prev.firstDate, range.start)
        assertEquals(next.lastDate, range.endInclusive)
    }
}
