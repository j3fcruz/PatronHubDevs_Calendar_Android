package com.patronhubdevs.calendar.domain.calendar

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** When "today" next changes in a zone. Used to refresh the home-screen widget right after midnight. */
object NextMidnight {
    const val DEFAULT_BUFFER_SECONDS = 5L

    /** Start of the next local day strictly after [now] (exactly at midnight, the NEXT midnight is returned). */
    fun after(now: Instant, zone: ZoneId): Instant =
        now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()

    /** Milliseconds to wait, plus a small buffer so the refresh never lands a hair before the date flips. */
    fun delayMillis(now: Instant, zone: ZoneId, bufferSeconds: Long = DEFAULT_BUFFER_SECONDS): Long =
        Duration.between(now, after(now, zone)).toMillis() + bufferSeconds * 1000
}
