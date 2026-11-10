package com.patronhubdevs.calendar.data

import com.patronhubdevs.calendar.data.local.Converters
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.HolidayCategory
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ConvertersTest {
    private val c = Converters()

    @Test fun `local date round trips as iso text`() {
        val d = LocalDate.of(2026, 11, 9)
        assertEquals("2026-11-09", c.fromLocalDate(d))
        assertEquals(d, c.toLocalDate(c.fromLocalDate(d)))
    }

    @Test fun `iso date text sorts chronologically`() {
        val a = c.fromLocalDate(LocalDate.of(2026, 2, 28))!!
        val b = c.fromLocalDate(LocalDate.of(2026, 11, 1))!!
        assertEquals(true, a < b)
    }

    @Test fun `instant round trips through epoch millis`() {
        val i = Instant.parse("2026-11-09T01:00:00Z")
        assertEquals(i.toEpochMilli(), c.fromInstant(i))
        assertEquals(i, c.toInstant(c.fromInstant(i)))
    }

    @Test fun `zone id round trips`() {
        val z = ZoneId.of("Asia/Manila")
        assertEquals("Asia/Manila", c.fromZoneId(z))
        assertEquals(z, c.toZoneId("Asia/Manila"))
    }

    @Test fun `date list round trips including empty`() {
        val list = listOf(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31))
        assertEquals(list, c.toLocalDateList(c.fromLocalDateList(list)))
        assertEquals(emptyList<LocalDate>(), c.toLocalDateList(c.fromLocalDateList(emptyList())))
    }

    @Test fun `nulls pass through`() {
        assertNull(c.fromLocalDate(null)); assertNull(c.toLocalDate(null))
        assertNull(c.fromInstant(null)); assertNull(c.toInstant(null))
        assertNull(c.fromZoneId(null)); assertNull(c.toZoneId(null))
        assertNull(c.fromLocalDateList(null)); assertNull(c.toLocalDateList(null))
    }

    @Test fun `enums round trip by name`() {
        HolidayCategory.values().forEach { assertEquals(it, c.toHolidayCategory(c.fromHolidayCategory(it))) }
        VerificationStatus.values().forEach { assertEquals(it, c.toVerificationStatus(c.fromVerificationStatus(it))) }
        GeographicScope.values().forEach { assertEquals(it, c.toGeographicScope(c.fromGeographicScope(it))) }
    }
}
