package com.patronhubdevs.calendar.core.datetime

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object DateTimeDefaults {
    /** Product default; user-selectable timezone arrives with the settings phase. */
    val DEFAULT_ZONE: ZoneId = ZoneId.of("Asia/Manila")
}

/** Single source of "now" and "which zone are we displaying in". Injected so logic stays testable. */
interface TimeProvider {
    fun now(): Instant
    fun zone(): ZoneId
    fun today(): LocalDate = now().atZone(zone()).toLocalDate()
}

class SystemTimeProvider(
    private val clock: Clock = Clock.systemUTC(),
    private val zoneProvider: () -> ZoneId = { DateTimeDefaults.DEFAULT_ZONE },
) : TimeProvider {
    override fun now(): Instant = clock.instant()
    override fun zone(): ZoneId = zoneProvider()
}
