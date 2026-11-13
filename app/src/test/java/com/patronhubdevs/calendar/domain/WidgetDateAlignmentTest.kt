package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.domain.calendar.MonthGridGenerator
import com.patronhubdevs.calendar.domain.calendar.NextMidnight
import com.patronhubdevs.calendar.domain.calendar.WeekCalculator
import com.patronhubdevs.calendar.domain.holidays.MiniJson
import com.patronhubdevs.calendar.testutil.FixedTimeProvider
import com.patronhubdevs.calendar.testutil.MANILA
import com.patronhubdevs.calendar.widget.month.MonthWidgetModelFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

class WidgetDateAlignmentTest {
    private val today = LocalDate.of(2026, 11, 9)
    private val en = Locale.ENGLISH

    @Suppress("UNCHECKED_CAST")
    private val oracle: Map<String, Map<String, List<List<String>>>> by lazy {
        val bytes = WidgetDateAlignmentTest::class.java.getResourceAsStream("/calendar/month_grid_oracle.json")!!.use { it.readBytes() }
        MiniJson.parse(bytes) as Map<String, Map<String, List<List<String>>>>
    }

    // ---- grid vs an independent implementation (Python's calendar module), 84 months x 2 week starts ----
    @Test fun `every month from 2024 to 2030 matches the independent calendar oracle exactly`() {
        var compared = 0
        for ((key, byStart) in oracle) {
            val month = YearMonth.parse(key)
            for ((startName, expectedWeeks) in byStart) {
                val first = DayOfWeek.valueOf(startName)
                val grid = MonthGridGenerator.generate(month, today, first, fixedSixWeeks = false)
                assertEquals("$key $startName", expectedWeeks, grid.weeks.map { w -> w.map { it.date.toString() } })
                compared++
            }
        }
        assertEquals(168, compared)
    }

    @Test fun `widget model cells use the very same dates as the oracle`() {
        for ((key, byStart) in oracle) {
            for ((startName, expectedWeeks) in byStart) {
                val model = MonthWidgetModelFactory.build(YearMonth.parse(key), today, DayOfWeek.valueOf(startName), emptySet(), en)
                assertEquals("$key $startName", expectedWeeks, model.weeks.map { w -> w.map { it.date.toString() } })
            }
        }
    }

    // ---- column/weekday alignment: the header letter above a column is the weekday of every date below it ----
    @Test fun `every cell sits under the header of its own weekday`() {
        for (first in listOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY)) {
            val order = WeekCalculator.orderedDays(first)
            for (m in 1..12) {
                val model = MonthWidgetModelFactory.build(YearMonth.of(2026, m), today, first, emptySet(), en)
                assertEquals(7, model.weekdayLabels.size)
                for (week in model.weeks) {
                    assertEquals(7, week.size)
                    week.forEachIndexed { col, cell ->
                        assertEquals("${cell.date} col $col", order[col], cell.date.dayOfWeek)
                        assertEquals(order[col].getDisplayName(java.time.format.TextStyle.NARROW, en), model.weekdayLabels[col])
                    }
                }
            }
        }
    }

    @Test fun `known calendar facts land in the right column`() {
        // Hand-checked: 2026-11-01 is a Sunday; 2026-11-09 a Monday; 2027-01-01 a Friday; 2028-02-29 a Tuesday.
        val sun = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), today, DayOfWeek.SUNDAY, emptySet(), en)
        assertEquals(LocalDate.of(2026, 11, 1), sun.weeks[0][0].date)
        assertEquals(LocalDate.of(2026, 11, 9), sun.weeks[1][1].date)         // Monday = column 1 when Sunday-first
        val jan = MonthWidgetModelFactory.build(YearMonth.of(2027, 1), today, DayOfWeek.SUNDAY, emptySet(), en)
        assertEquals(LocalDate.of(2027, 1, 1), jan.weeks[0][5].date)          // Friday = column 5
        val leap = MonthWidgetModelFactory.build(YearMonth.of(2028, 2), today, DayOfWeek.SUNDAY, emptySet(), en)
        assertEquals(LocalDate.of(2028, 2, 29), leap.weeks.flatten().single { it.date.dayOfMonth == 29 && it.isInMonth }.date)
        assertEquals(DayOfWeek.TUESDAY, LocalDate.of(2028, 2, 29).dayOfWeek)
    }

    // ---- today marker ----
    @Test fun `exactly one cell is today and it carries todays date`() {
        val model = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), today, DayOfWeek.SUNDAY, emptySet(), en)
        val cell = model.weeks.flatten().single { it.isToday }
        assertEquals(today, cell.date)
        assertEquals("9", cell.label)
    }

    @Test fun `today follows the manila date across the midnight boundary`() {
        // 2026-11-11T15:59:59Z is 23:59:59 in Manila (UTC+8); one second later it is Nov 12.
        assertEquals(LocalDate.of(2026, 11, 11), FixedTimeProvider(Instant.parse("2026-11-11T15:59:59Z"), MANILA).today())
        assertEquals(LocalDate.of(2026, 11, 12), FixedTimeProvider(Instant.parse("2026-11-11T16:00:00Z"), MANILA).today())
        val before = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), LocalDate.of(2026, 11, 11), DayOfWeek.SUNDAY, emptySet(), en)
        val after = MonthWidgetModelFactory.build(YearMonth.of(2026, 11), LocalDate.of(2026, 11, 12), DayOfWeek.SUNDAY, emptySet(), en)
        assertEquals("11", before.weeks.flatten().single { it.isToday }.label)
        assertEquals("12", after.weeks.flatten().single { it.isToday }.label)
    }

    @Test fun `year end rolls the widget into january`() {
        val dec31 = MonthWidgetModelFactory.monthFor(LocalDate.of(2026, 12, 31), 0)
        val jan1 = MonthWidgetModelFactory.monthFor(LocalDate.of(2027, 1, 1), 0)
        assertEquals(YearMonth.of(2026, 12), dec31); assertEquals(YearMonth.of(2027, 1), jan1)
        val model = MonthWidgetModelFactory.build(jan1, LocalDate.of(2027, 1, 1), DayOfWeek.SUNDAY, emptySet(), en)
        assertTrue(model.isCurrentMonth)
        assertEquals(LocalDate.of(2027, 1, 1), model.weeks.flatten().single { it.isToday }.date)
    }

    // ---- stale browsed month ----
    @Test fun `a browsed month does not survive the date changing`() {
        val d1 = LocalDate.of(2026, 11, 30); val d2 = LocalDate.of(2026, 12, 1)
        assertEquals(-1, MonthWidgetModelFactory.effectiveOffset(d1.toString(), -1, d1))   // same day: keep browsing
        assertEquals(0, MonthWidgetModelFactory.effectiveOffset(d1.toString(), -1, d2))    // next day: back to the current month
        assertEquals(0, MonthWidgetModelFactory.effectiveOffset(null, 5, d1))              // never anchored
        assertEquals(MonthWidgetModelFactory.MAX_OFFSET, MonthWidgetModelFactory.effectiveOffset(d1.toString(), 99_999, d1))
        assertEquals(YearMonth.of(2026, 12), MonthWidgetModelFactory.monthFor(d2, MonthWidgetModelFactory.effectiveOffset(d1.toString(), -1, d2)))
    }

    // ---- midnight refresh timing ----
    @Test fun `next midnight in manila is computed from the manila date not utc`() {
        val now = Instant.parse("2026-11-11T15:59:30Z")                       // 23:59:30 Manila
        assertEquals(Instant.parse("2026-11-11T16:00:00Z"), NextMidnight.after(now, MANILA))
        assertEquals(30_000L + 5_000L, NextMidnight.delayMillis(now, MANILA))
        val noon = Instant.parse("2026-11-11T04:00:00Z")                      // 12:00 Manila
        assertEquals(12L * 3_600_000 + 5_000, NextMidnight.delayMillis(noon, MANILA))
    }

    @Test fun `exactly at midnight the next refresh is a full day away`() {
        val atMidnight = Instant.parse("2026-11-11T16:00:00Z")
        assertEquals(Instant.parse("2026-11-12T16:00:00Z"), NextMidnight.after(atMidnight, MANILA))
        assertEquals(24L * 3_600_000 + 5_000, NextMidnight.delayMillis(atMidnight, MANILA))
    }

    @Test fun `daylight saving zones get a 23 hour day`() {
        val ny = ZoneId.of("America/New_York")
        val start = Instant.parse("2027-03-14T05:00:00Z")                      // 00:00 EST, the day clocks jump forward
        assertEquals(Instant.parse("2027-03-15T04:00:00Z"), NextMidnight.after(start, ny))   // next midnight is 00:00 EDT
        assertFalse(NextMidnight.delayMillis(start, ny) == 24L * 3_600_000 + 5_000)
        assertEquals(23L * 3_600_000 + 5_000, NextMidnight.delayMillis(start, ny))
    }

    @Test fun `leap day and year end are reached correctly`() {
        assertEquals(Instant.parse("2028-02-28T16:00:00Z"), NextMidnight.after(Instant.parse("2028-02-28T01:00:00Z"), MANILA)) // Feb 29 00:00 Manila
        assertEquals(Instant.parse("2026-12-31T16:00:00Z"), NextMidnight.after(Instant.parse("2026-12-31T10:00:00Z"), MANILA)) // Jan 1 00:00 Manila
    }
}
