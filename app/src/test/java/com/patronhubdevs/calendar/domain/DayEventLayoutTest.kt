package com.patronhubdevs.calendar.domain

import com.patronhubdevs.calendar.domain.calendar.DayEventLayout
import com.patronhubdevs.calendar.domain.calendar.TimedSegment
import com.patronhubdevs.calendar.testutil.MANILA
import com.patronhubdevs.calendar.testutil.allDay
import com.patronhubdevs.calendar.testutil.timed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class DayEventLayoutTest {
    private val day = LocalDate.of(2026, 11, 9)
    private fun seg(id: String, s: Int, e: Int) = TimedSegment(id, s, e)

    @Test fun `non overlapping events use a single column`() {
        val out = DayEventLayout.layout(listOf(seg("a", 60, 120), seg("b", 120, 180)))
        assertEquals(listOf(0, 0), out.map { it.column })
        assertEquals(listOf(1, 1), out.map { it.columnCount })
    }

    @Test fun `overlapping events sit side by side`() {
        val out = DayEventLayout.layout(listOf(seg("a", 60, 180), seg("b", 90, 150)))
        val byId = out.associateBy { it.segment.eventId }
        assertEquals(0, byId.getValue("a").column)
        assertEquals(1, byId.getValue("b").column)
        assertEquals(2, byId.getValue("a").columnCount)
        assertEquals(2, byId.getValue("b").columnCount)
    }

    @Test fun `a freed column is reused and clusters are independent`() {
        val out = DayEventLayout.layout(
            listOf(seg("a", 0, 60), seg("b", 30, 90), seg("c", 60, 120), seg("d", 300, 360)),
        ).associateBy { it.segment.eventId }
        assertEquals(0, out.getValue("a").column)
        assertEquals(1, out.getValue("b").column)
        assertEquals(0, out.getValue("c").column) // reuses a's lane
        assertEquals(2, out.getValue("c").columnCount)
        assertEquals(1, out.getValue("d").columnCount)
    }

    @Test fun `very short events still reserve minimum visual height for overlap`() {
        val out = DayEventLayout.layout(listOf(seg("a", 100, 100), seg("b", 105, 130))).associateBy { it.segment.eventId }
        assertEquals(2, out.getValue("a").columnCount)
    }

    @Test fun `empty input gives empty layout`() {
        assertEquals(0, DayEventLayout.layout(emptyList()).size)
    }

    @Test fun `segment clips overnight event to each day`() {
        // 22:00 Manila Nov 9 -> 02:00 Manila Nov 10
        val e = timed("n", "2026-11-09T14:00:00Z", "2026-11-09T18:00:00Z")
        assertEquals(TimedSegment("n", 22 * 60, 24 * 60), DayEventLayout.segmentFor(e, day, MANILA))
        assertEquals(TimedSegment("n", 0, 2 * 60), DayEventLayout.segmentFor(e, day.plusDays(1), MANILA))
        assertNull(DayEventLayout.segmentFor(e, day.plusDays(2), MANILA))
    }

    @Test fun `segment ending at midnight stops at 1440 and not next day`() {
        val e = timed("m", "2026-11-09T12:00:00Z", "2026-11-09T16:00:00Z") // 20:00 -> 00:00 Manila
        assertEquals(TimedSegment("m", 20 * 60, 24 * 60), DayEventLayout.segmentFor(e, day, MANILA))
        assertNull(DayEventLayout.segmentFor(e, day.plusDays(1), MANILA))
    }

    @Test fun `all-day events have no segment`() {
        assertNull(DayEventLayout.segmentFor(allDay("x", day), day, MANILA))
    }

    @Test fun `zero length event gets a zero minute segment on its day`() {
        val e = timed("z", "2026-11-09T01:00:00Z", "2026-11-09T01:00:00Z") // 09:00 Manila
        assertEquals(TimedSegment("z", 540, 540), DayEventLayout.segmentFor(e, day, MANILA))
    }
}
