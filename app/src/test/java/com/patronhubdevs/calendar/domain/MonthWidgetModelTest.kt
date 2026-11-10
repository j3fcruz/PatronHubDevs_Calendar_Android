package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.widget.month.MonthWidgetModelFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class MonthWidgetModelTest {
    private val today = LocalDate.of(2026, 11, 9)
    private val en = Locale.ENGLISH

    @Test fun `offset zero is the current month and positive offset moves forward across years`() {
        assertEquals(YearMonth.of(2026, 11), MonthWidgetModelFactory.monthFor(today, 0))
        assertEquals(YearMonth.of(2027, 1), MonthWidgetModelFactory.monthFor(today, 2))
        assertEquals(YearMonth.of(2025, 12), MonthWidgetModelFactory.monthFor(today, -11))
    }

    @Test fun `offset is clamped so browsing cannot run away`() {
        assertEquals(MonthWidgetModelFactory.MAX_OFFSET, MonthWidgetModelFactory.clampOffset(10_000))
        assertEquals(-MonthWidgetModelFactory.MAX_OFFSET, MonthWidgetModelFactory.clampOffset(-10_000))
    }

    @Test fun `model has title, weekday header and today highlight for the current month`() {
        val model = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), today, DayOfWeek.SUNDAY, emptySet(), en)
        assertEquals("November 2026", model.title)
        assertEquals(listOf("S", "M", "T", "W", "T", "F", "S"), model.weekdayLabels)
        assertTrue(model.isCurrentMonth)
        val todayCells = model.weeks.flatten().filter { it.isToday }
        assertEquals(1, todayCells.size)
        assertEquals("9", todayCells.single().label)
    }

    @Test fun `event markers appear only on dates that have events`() {
        val withEvents = setOf(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 20))
        val model = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), today, DayOfWeek.SUNDAY, withEvents, en)
        val marked = model.weeks.flatten().filter { it.hasEvents }.map { it.date }.toSet()
        assertEquals(withEvents, marked)
    }

    @Test fun `browsing another month is not flagged current and has no today highlight`() {
        val model = MonthWidgetModelFactory.build(YearMonth.of(2027, 2), today, DayOfWeek.SUNDAY, emptySet(), en)
        assertFalse(model.isCurrentMonth)
        assertEquals(0, model.weeks.flatten().count { it.isToday })
    }

    @Test fun `grid range matches the rendered weeks and uses compact rows`() {
        val month = YearMonth.of(2026, 2) // 28 days starting on a Sunday: exactly 4 rows
        val range = MonthWidgetModelFactory.gridRange(month, today, DayOfWeek.SUNDAY)
        val model = MonthWidgetModelFactory.build(month, today, DayOfWeek.SUNDAY, emptySet(), en)
        assertEquals(4, model.weeks.size)
        assertEquals(model.weeks.first().first().date, range.start)
        assertEquals(model.weeks.last().last().date, range.endInclusive)
    }

    @Test fun `monday first rotates the weekday header`() {
        val model = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), today, DayOfWeek.MONDAY, emptySet(), en)
        assertEquals(listOf("M", "T", "W", "T", "F", "S", "S"), model.weekdayLabels)
    }
}
