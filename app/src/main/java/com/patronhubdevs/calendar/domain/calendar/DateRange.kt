package com.patronhubdevs.calendar.domain.calendar

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Inclusive range of calendar dates. */
data class DateRange(val start: LocalDate, val endInclusive: LocalDate) {
    init {
        require(!endInclusive.isBefore(start)) { "endInclusive ($endInclusive) is before start ($start)" }
    }

    operator fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(endInclusive)

    fun dates(): List<LocalDate> {
        val out = ArrayList<LocalDate>()
        var d = start
        while (!d.isAfter(endInclusive)) {
            out += d
            d = d.plusDays(1)
        }
        return out
    }

    fun intersect(other: DateRange): DateRange? {
        val s = if (start.isAfter(other.start)) start else other.start
        val e = if (endInclusive.isBefore(other.endInclusive)) endInclusive else other.endInclusive
        return if (e.isBefore(s)) null else DateRange(s, e)
    }

    /** Half-open instant interval [startInstant, endInstantExclusive) covering this range in [zone]. */
    fun toInstants(zone: ZoneId): Pair<Instant, Instant> =
        start.atStartOfDay(zone).toInstant() to endInclusive.plusDays(1).atStartOfDay(zone).toInstant()
}
