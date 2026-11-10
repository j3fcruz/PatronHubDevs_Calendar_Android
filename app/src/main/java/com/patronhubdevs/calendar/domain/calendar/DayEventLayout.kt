package com.patronhubdevs.calendar.domain.calendar

import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventTime
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** A timed event clipped to one day, in minutes since local midnight (0..1440). */
data class TimedSegment(val eventId: String, val startMinute: Int, val endMinute: Int)

/** A segment with its side-by-side lane. [columnCount] is the lane count of its overlap cluster. */
data class PositionedSegment(val segment: TimedSegment, val column: Int, val columnCount: Int)

object DayEventLayout {
    /** Segments shorter than this are drawn this tall and treated as this long for overlap. */
    const val MIN_VISUAL_MINUTES = 20

    fun segmentFor(event: Event, date: LocalDate, zone: ZoneId): TimedSegment? {
        val t = event.time as? EventTime.Timed ?: return null
        val dayStart = date.atStartOfDay(zone).toInstant()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
        val zeroLength = t.end == t.start
        val onDay = if (zeroLength) {
            !t.start.isBefore(dayStart) && t.start.isBefore(dayEnd)
        } else {
            t.end.isAfter(dayStart) && t.start.isBefore(dayEnd)
        }
        if (!onDay) return null
        val s = minutes(dayStart, if (t.start.isAfter(dayStart)) t.start else dayStart)
        val e = minutes(dayStart, if (t.end.isBefore(dayEnd)) t.end else dayEnd)
        return TimedSegment(event.id, s, maxOf(s, e))
    }

    private fun minutes(from: Instant, to: Instant): Int = Duration.between(from, to).toMinutes().toInt()

    private fun visualEnd(s: TimedSegment): Int = maxOf(s.endMinute, s.startMinute + MIN_VISUAL_MINUTES)

    /** Greedy column packing: overlapping events share a cluster and sit side by side. */
    fun layout(segments: List<TimedSegment>): List<PositionedSegment> {
        val sorted = segments.sortedWith(
            compareBy<TimedSegment>({ it.startMinute }, { -it.endMinute }, { it.eventId }),
        )
        val result = ArrayList<PositionedSegment>(sorted.size)
        var cluster = ArrayList<Pair<TimedSegment, Int>>()
        val columnEnds = ArrayList<Int>()
        var clusterEnd = Int.MIN_VALUE

        fun flush() {
            val count = columnEnds.size
            cluster.forEach { (seg, col) -> result += PositionedSegment(seg, col, count) }
            cluster = ArrayList()
            columnEnds.clear()
            clusterEnd = Int.MIN_VALUE
        }

        for (seg in sorted) {
            if (cluster.isNotEmpty() && seg.startMinute >= clusterEnd) flush()
            val end = visualEnd(seg)
            var col = columnEnds.indexOfFirst { it <= seg.startMinute }
            if (col == -1) {
                col = columnEnds.size
                columnEnds += end
            } else {
                columnEnds[col] = end
            }
            cluster += seg to col
            clusterEnd = maxOf(clusterEnd, end)
        }
        if (cluster.isNotEmpty()) flush()
        return result
    }
}
