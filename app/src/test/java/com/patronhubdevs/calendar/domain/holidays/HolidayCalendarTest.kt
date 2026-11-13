package com.patronhubdevs.calendar.domain.holidays

import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.testutil.Fixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HolidayCalendarTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)
    private val v1 by lazy { Fixtures.holidays("valid_production") }

    private fun holiday(
        id: String, date: LocalDate, name: String, category: HolidayCategory = HolidayCategory.REGULAR,
        scope: GeographicScope = GeographicScope.NATIONAL, status: VerificationStatus = VerificationStatus.OFFICIAL,
        filipino: String? = null,
    ) = Holiday(id, date, name, filipino, category, scope,
        if (scope == GeographicScope.NATIONAL) listOf("PH") else listOf("X"), emptyList(), "1", status, null)

    // ---- classification ----
    @Test fun `eid holidays are recognised by their proclamation names and stay legally regular`() {
        val fitr = v1.single { it.date == d(2026, 3, 20) }
        val adha = v1.single { it.date == d(2026, 5, 27) }
        assertEquals(HolidayDisplayCategory.EID_AL_FITR, HolidayClassifier.displayCategory(fitr))
        assertEquals(HolidayDisplayCategory.EID_AL_ADHA, HolidayClassifier.displayCategory(adha))
        assertEquals(HolidayCategory.REGULAR, fitr.category)
        for (variant in listOf("Eidul Fitr", "Eid al-Fitr", "Eid'l Fitr", "EID'L FITR")) {
            assertEquals(variant, HolidayDisplayCategory.EID_AL_FITR, HolidayClassifier.displayCategory(holiday("a", d(2026, 1, 1), variant)))
        }
    }

    @Test fun `legal classes map to display categories and additional special days count as special non-working`() {
        fun cat(date: LocalDate) = HolidayClassifier.displayCategory(v1.single { it.date == date })
        assertEquals(HolidayDisplayCategory.REGULAR_HOLIDAY, cat(d(2026, 12, 25)))
        assertEquals(HolidayDisplayCategory.SPECIAL_NON_WORKING, cat(d(2026, 8, 21)))
        assertEquals(HolidayDisplayCategory.SPECIAL_NON_WORKING, cat(d(2026, 12, 24)))   // ADDITIONAL_SPECIAL_NON_WORKING in the data
        assertEquals(HolidayDisplayCategory.SPECIAL_WORKING, cat(d(2026, 2, 25)))
    }

    @Test fun `provisional and local win over the legal class`() {
        assertEquals(HolidayDisplayCategory.PROVISIONAL_HOLIDAY,
            HolidayClassifier.displayCategory(holiday("p", d(2027, 3, 10), "Eid'l Fitr", status = VerificationStatus.PENDING_VERIFICATION)))
        assertEquals(HolidayDisplayCategory.LOCAL_HOLIDAY,
            HolidayClassifier.displayCategory(holiday("l", d(2026, 6, 15), "Local day", scope = GeographicScope.CITY)))
    }

    @Test fun `a special working day is never treated as non-working`() {
        val edsa = v1.single { it.date == d(2026, 2, 25) }
        assertFalse(HolidayClassifier.isNonWorking(edsa))
        assertTrue(HolidayClassifier.isNonWorking(v1.single { it.date == d(2026, 1, 1) }))
        assertTrue(HolidayClassifier.isNonWorking(v1.single { it.date == d(2026, 8, 21) }))
    }

    // ---- date mapping ----
    @Test fun `holidays map to the exact local date`() {
        val map = HolidayDayMapper.byDate(v1, DateRange(d(2026, 1, 1), d(2026, 12, 31)))
        assertEquals("New Year's Day", map.getValue(d(2026, 1, 1)).single().name)
        assertEquals("Independence Day", map.getValue(d(2026, 6, 12)).single().name)
        assertNull(map[d(2026, 6, 13)])
        assertTrue(map.keys.all { it.year == 2026 })
    }

    @Test fun `several holidays on one date are all kept with non-working first`() {
        val same = d(2026, 4, 4)
        val list = listOf(
            holiday("b", same, "Working observance", HolidayCategory.SPECIAL_WORKING),
            holiday("a", same, "Black Saturday", HolidayCategory.ADDITIONAL_SPECIAL_NON_WORKING),
            holiday("c", same, "City fiesta", scope = GeographicScope.CITY),
        )
        val day = HolidayDayMapper.byDate(list, DateRange(same, same)).getValue(same)
        assertEquals(3, day.size)
        assertEquals("Working observance", day.last().name)       // the working day sorts after the days off
        assertEquals(setOf("Black Saturday", "City fiesta"), day.take(2).map { it.name }.toSet())
    }

    @Test fun `year transition keeps december and january holidays on the right sides`() {
        val all = v1 + Fixtures.holidays("valid_production").filter { it.date.year == 2027 }.distinct()
        val map = HolidayDayMapper.byDate(all.distinctBy { it.id }, DateRange(d(2026, 12, 28), d(2027, 1, 3)))
        assertEquals(listOf(d(2026, 12, 30), d(2026, 12, 31), d(2027, 1, 1)), map.keys.sorted())
        assertEquals("Last Day of the Year", map.getValue(d(2026, 12, 31)).single().name)
        assertEquals("New Year's Day", map.getValue(d(2027, 1, 1)).single().name)
    }

    @Test fun `category filter keeps only the selected display categories`() {
        val only = HolidayDayMapper.byDate(v1, DateRange(d(2026, 1, 1), d(2027, 12, 31)), setOf(HolidayDisplayCategory.SPECIAL_WORKING))
        assertEquals(listOf(d(2026, 2, 25), d(2027, 2, 25)), only.keys.sorted())
        val eid = HolidayDayMapper.byDate(v1, DateRange(d(2026, 1, 1), d(2026, 12, 31)),
            setOf(HolidayDisplayCategory.EID_AL_FITR, HolidayDisplayCategory.EID_AL_ADHA))
        assertEquals(listOf(d(2026, 3, 20), d(2026, 5, 27)), eid.keys.sorted())
        assertTrue(HolidayDayMapper.byDate(v1, DateRange(d(2026, 1, 1), d(2026, 12, 31)), emptySet()).isEmpty())
    }

    @Test fun `list filter by display category works for the holidays screen`() {
        val r = HolidayFilters.apply(v1, HolidayFilter(year = 2026, displayCategories = setOf(HolidayDisplayCategory.EID_AL_ADHA)))
        assertEquals(listOf("Eid'l Adha"), r.map { it.name })
    }

    // ---- corrections and cancellations as seen on the calendar ----
    @Test fun `an eid date correction moves the marker and a cancellation removes it`() {
        val march = DateRange(d(2026, 3, 1), d(2026, 3, 31))
        val may = DateRange(d(2026, 5, 1), d(2026, 5, 31))
        val before = Fixtures.holidays("valid_production")
        val after = Fixtures.holidays("valid_amended_2026_2")

        val eid = setOf(HolidayDisplayCategory.EID_AL_FITR, HolidayDisplayCategory.EID_AL_ADHA)
        assertEquals(listOf(d(2026, 3, 20)), HolidayDayMapper.byDate(before, march, eid).keys.toList())
        assertEquals(listOf(d(2026, 3, 21)), HolidayDayMapper.byDate(after, march, eid).keys.toList())
        assertEquals(listOf(d(2026, 5, 27)), HolidayDayMapper.byDate(before, may, eid).keys.toList())
        assertTrue(HolidayDayMapper.byDate(after, may, eid).isEmpty())                     // cancelled: not drawn
        assertTrue(HolidayDayMapper.byDate(after, may).containsKey(d(2026, 5, 1)))         // unrelated holidays unaffected
        assertEquals(VerificationStatus.CANCELLED, after.single { it.name == "Eid'l Adha" }.status) // but still on record
    }

    // ---- labels ----
    @Test fun `filipino name is used only when it exists and the language is filipino`() {
        val h = holiday("n", d(2026, 6, 12), "Independence Day", filipino = "Araw ng Kalayaan")
        assertEquals("Araw ng Kalayaan", h.nameFor("fil"))
        assertEquals("Araw ng Kalayaan", h.nameFor("tl"))
        assertEquals("Independence Day", h.nameFor("en"))
        assertEquals("Independence Day", holiday("m", d(2026, 6, 12), "Independence Day").nameFor("fil"))
    }
}
