package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.events.EventDayMapper
import com.patronhubdevs.calendar.testutil.MANILA
import com.patronhubdevs.calendar.testutil.allDay
import com.patronhubdevs.calendar.testutil.timed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class EventDayMapperTest {
    private fun d(day: Int) = LocalDate.of(2026, 11, day)
    private val week = DateRange(d(8), d(14))

    @Test fun `all-day multi-day event covers each date inclusively`() {
        val map = EventDayMapper.groupByDate(listOf(allDay("trip", d(9), d(11))), week, MANILA)
        assertEquals(setOf(d(9), d(10), d(11)), map.keys)
    }

    @Test fun `all-day event is clipped to the requested range`() {
        val map = EventDayMapper.groupByDate(listOf(allDay("long", d(1), d(30))), week, MANILA)
        assertEquals(week.dates().toSet(), map.keys)
    }

    @Test fun `timed event is placed on the manila date not the utc date`() {
        // 2026-11-09 23:30 Manila == 2026-11-09 15:30Z; 2026-11-10 00:30 Manila == 2026-11-09 16:30Z
        val late = timed("late", "2026-11-09T15:30:00Z", "2026-11-09T16:00:00Z")
        val map = EventDayMapper.groupByDate(listOf(late), week, MANILA)
        assertEquals(setOf(d(9)), map.keys)
        // Same instants viewed from UTC fall on the 9th too, but 16:30Z is the 10th in Manila.
        val after = timed("after", "2026-11-09T16:30:00Z", "2026-11-09T17:00:00Z")
        assertEquals(setOf(d(10)), EventDayMapper.groupByDate(listOf(after), week, MANILA).keys)
        assertEquals(setOf(d(9)), EventDayMapper.groupByDate(listOf(after), week, ZoneId.of("UTC")).keys)
    }

    @Test fun `timed event crossing midnight appears on both days`() {
        // 22:00 Manila on the 9th to 02:00 Manila on the 10th.
        val e = timed("overnight", "2026-11-09T14:00:00Z", "2026-11-09T18:00:00Z")
        assertEquals(setOf(d(9), d(10)), EventDayMapper.groupByDate(listOf(e), week, MANILA).keys)
    }

    @Test fun `timed event ending exactly at midnight does not spill into next day`() {
        // 20:00 Manila to 00:00 Manila next day.
        val e = timed("ends-midnight", "2026-11-09T12:00:00Z", "2026-11-09T16:00:00Z")
        assertEquals(setOf(d(9)), EventDayMapper.groupByDate(listOf(e), week, MANILA).keys)
    }

    @Test fun `zero length timed event occupies its start day`() {
        val e = timed("instant", "2026-11-09T01:00:00Z", "2026-11-09T01:00:00Z")
        assertEquals(setOf(d(9)), EventDayMapper.groupByDate(listOf(e), week, MANILA).keys)
    }

    @Test fun `events outside the range are ignored`() {
        val e = allDay("later", LocalDate.of(2027, 1, 1))
        assertTrue(EventDayMapper.groupByDate(listOf(e), week, MANILA).isEmpty())
    }

    @Test fun `day order is all-day first then by start then title`() {
        val a = timed("b-late", "2026-11-09T06:00:00Z", "2026-11-09T07:00:00Z", title = "Late")
        val b = timed("a-early", "2026-11-09T01:00:00Z", "2026-11-09T02:00:00Z", title = "Early")
        val c = allDay("allday", d(9), title = "Zebra")
        val list = EventDayMapper.groupByDate(listOf(a, b, c), week, MANILA).getValue(d(9))
        assertEquals(listOf("allday", "a-early", "b-late"), list.map { it.id })
    }

    @Test fun `covered dates for all-day single day`() {
        val r = EventDayMapper.coveredDates(allDay("x", d(9)), MANILA)
        assertEquals(DateRange(d(9), d(9)), r)
        assertFalse(r.dates().isEmpty())
    }
}
