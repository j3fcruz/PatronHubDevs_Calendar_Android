package com.patronhubdevs.calendar.domain.holidays

import com.patronhubdevs.calendar.testutil.Fixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class StatutoryHolidaysTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)
    private val signed by lazy { Fixtures.holidays("valid_production") }

    @Test fun `easter is computed correctly for known years`() {
        val expected = mapOf(
            2024 to d(2024, 3, 31), 2025 to d(2025, 4, 20), 2026 to d(2026, 4, 5), 2027 to d(2027, 3, 28),
            2028 to d(2028, 4, 16), 2029 to d(2029, 4, 1), 2030 to d(2030, 4, 21),
        )
        expected.forEach { (year, date) -> assertEquals("Easter $year", date, StatutoryHolidays.easterSunday(year)) }
    }

    @Test fun `holy week and national heroes day move every year`() {
        fun named(year: Int, name: String) = StatutoryHolidays.forYear(year).single { it.name == name }.date
        assertEquals(d(2028, 4, 13), named(2028, "Maundy Thursday"))
        assertEquals(d(2028, 4, 14), named(2028, "Good Friday"))
        assertEquals(d(2029, 3, 29), named(2029, "Maundy Thursday"))
        assertEquals(d(2028, 8, 28), named(2028, "National Heroes Day"))
        (2026..2040).forEach { y ->
            val heroes = named(y, "National Heroes Day")
            assertEquals(DayOfWeek.MONDAY, heroes.dayOfWeek)
            assertEquals(8, heroes.monthValue)
            assertTrue("last Monday of August $y", heroes.plusDays(7).monthValue != 8)
        }
    }

    @Test fun `generated dates and classes agree with the signed 2026 and 2027 data`() {
        // Cross-check of the rules against independent signed data: every generated holiday that the signed set
        // also contains must have the same date and legal class.
        var compared = 0
        listOf(2026, 2027).forEach { year ->
            StatutoryHolidays.forYear(year).forEach { g ->
                val s = signed.firstOrNull { it.date.year == year && (it.name == g.name || it.name.replace("the ", "") == g.name.replace("the ", "")) }
                if (s != null) {
                    assertEquals("${g.name} $year date", s.date, g.date)
                    assertEquals("${g.name} $year class", s.category, g.category)
                    compared++
                }
            }
        }
        assertTrue("compared only $compared holidays", compared >= 26)
    }

    @Test fun `generated holidays are provisional national and sourceless`() {
        StatutoryHolidays.forYear(2030).forEach {
            assertEquals(VerificationStatus.PENDING_VERIFICATION, it.status)
            assertEquals(HolidayDisplayCategory.PROVISIONAL_HOLIDAY, HolidayClassifier.displayCategory(it))
            assertEquals(GeographicScope.NATIONAL, it.scope)
            assertNull(it.source)
            assertEquals(StatutoryHolidays.BASIS, it.statutoryBasis)
            assertTrue(it.id.startsWith(StatutoryHolidays.ID_PREFIX))
            assertNull(it.filipinoName)
        }
        assertEquals(StatutoryHolidays.forYear(2030).size, StatutoryHolidays.forYear(2030).map { it.id }.toSet().size)
    }

    @Test fun `proclaimed-only holidays are never generated`() {
        val names = (2026..2030).flatMap { StatutoryHolidays.forYear(it) }.map { it.name }.toSet()
        listOf("Eid'l Fitr", "Eid'l Adha", "Chinese New Year", "Black Saturday", "All Souls' Day", "Christmas Eve").forEach {
            assertFalse(it, it in names)
        }
    }

    @Test fun `years fully covered by signed data get no generated duplicates`() {
        assertTrue(StatutoryHolidays.supplement(signed, 2026..2026).isEmpty())
        // 2027 signed data has no Black Saturday/Christmas Eve, which are never generated, so nothing is added either.
        assertTrue(StatutoryHolidays.supplement(signed, 2027..2027).isEmpty())
    }

    @Test fun `uncovered years are filled in and do not touch covered ones`() {
        val extra = StatutoryHolidays.supplement(signed, 2026..2030)
        assertTrue(extra.none { it.date.year in 2026..2027 })
        assertEquals(setOf(2028, 2029, 2030), extra.map { it.date.year }.toSet())
        assertEquals(14 * 3, extra.size)
    }

    @Test fun `a signed record that moved a holiday wins by name and a cancelled one is not resurrected`() {
        fun signedRecord(id: String, date: LocalDate, name: String, status: VerificationStatus = VerificationStatus.OFFICIAL) =
            Holiday(id, date, name, null, HolidayCategory.REGULAR, GeographicScope.NATIONAL, listOf("PH"), emptyList(), "1", status, null)
        val moved = signedRecord("m", d(2028, 8, 25), "National Heroes Day")
        val cancelled = signedRecord("c", d(2028, 4, 9), "Araw ng Kagitingan", VerificationStatus.CANCELLED)
        val extra = StatutoryHolidays.supplement(listOf(moved, cancelled), 2028..2028)
        assertTrue(extra.none { it.name == "National Heroes Day" })
        assertTrue(extra.none { it.name == "Araw ng Kagitingan" })
        assertTrue(extra.any { it.name == "Labor Day" })
    }

    @Test fun `a local holiday on the same date does not hide a national one`() {
        val local = Holiday("l", d(2028, 8, 21), "Founding Day", null, HolidayCategory.SPECIAL_NON_WORKING, GeographicScope.CITY,
            listOf("X"), emptyList(), "1", VerificationStatus.OFFICIAL, null)
        val extra = StatutoryHolidays.supplement(listOf(local), 2028..2028)
        assertTrue(extra.any { it.name == "Ninoy Aquino Day" })
    }
}
