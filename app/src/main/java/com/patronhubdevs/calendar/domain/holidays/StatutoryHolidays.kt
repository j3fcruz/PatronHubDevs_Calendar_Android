package com.patronhubdevs.calendar.domain.holidays

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Philippine holidays fixed by law (not by a yearly proclamation), computed for any year so the calendar keeps
 * working between annual dataset releases: fixed dates, Holy Week (from the date of Easter) and
 * National Heroes Day (last Monday of August).
 *
 * These are NOT verified data. They are returned as [VerificationStatus.PENDING_VERIFICATION] (shown as
 * "Provisional") with no source document, and they never replace the signed dataset: [supplement] skips any
 * holiday the signed data already has. Not included, because only a proclamation fixes them: Eid'l Fitr, Eid'l Adha,
 * Chinese New Year, Black Saturday, All Souls' Day, Christmas Eve and other additional or special working days.
 */
object StatutoryHolidays {
    const val ID_PREFIX = "ph-statutory-"
    const val BASIS = "Philippine Administrative Code, Book I, Chapter 7, Section 26, as amended"

    private class Rule(
        val key: String,
        val name: String,
        val category: HolidayCategory,
        /** Matches how the signed dataset names the same holiday, so a moved or renamed record still wins. */
        val signedName: Regex,
        val dateFor: (Int) -> LocalDate,
    )

    private fun fixed(month: Int, day: Int): (Int) -> LocalDate = { y -> LocalDate.of(y, month, day) }
    private fun rx(p: String) = Regex(p, RegexOption.IGNORE_CASE)

    private val rules: List<Rule> = listOf(
        Rule("new-years-day", "New Year's Day", HolidayCategory.REGULAR, rx("^new year'?s? day"), fixed(1, 1)),
        Rule("maundy-thursday", "Maundy Thursday", HolidayCategory.REGULAR, rx("maundy"), { y -> easterSunday(y).minusDays(3) }),
        Rule("good-friday", "Good Friday", HolidayCategory.REGULAR, rx("good friday"), { y -> easterSunday(y).minusDays(2) }),
        Rule("araw-ng-kagitingan", "Araw ng Kagitingan", HolidayCategory.REGULAR, rx("kagitingan|day of valor"), fixed(4, 9)),
        Rule("labor-day", "Labor Day", HolidayCategory.REGULAR, rx("labou?r day"), fixed(5, 1)),
        Rule("independence-day", "Independence Day", HolidayCategory.REGULAR, rx("independence day"), fixed(6, 12)),
        Rule("ninoy-aquino-day", "Ninoy Aquino Day", HolidayCategory.SPECIAL_NON_WORKING, rx("ninoy|aquino day"), fixed(8, 21)),
        Rule("national-heroes-day", "National Heroes Day", HolidayCategory.REGULAR, rx("heroes"), { y -> lastMonday(y, 8) }),
        Rule("all-saints-day", "All Saints' Day", HolidayCategory.SPECIAL_NON_WORKING, rx("all saints"), fixed(11, 1)),
        Rule("bonifacio-day", "Bonifacio Day", HolidayCategory.REGULAR, rx("bonifacio"), fixed(11, 30)),
        Rule("immaculate-conception", "Feast of the Immaculate Conception of Mary", HolidayCategory.SPECIAL_NON_WORKING, rx("immaculate"), fixed(12, 8)),
        Rule("christmas-day", "Christmas Day", HolidayCategory.REGULAR, rx("^christmas(?! eve)"), fixed(12, 25)),
        Rule("rizal-day", "Rizal Day", HolidayCategory.REGULAR, rx("rizal"), fixed(12, 30)),
        Rule("last-day-of-the-year", "Last Day of the Year", HolidayCategory.SPECIAL_NON_WORKING, rx("last day of the year|new year'?s eve"), fixed(12, 31)),
    )

    /** Western Easter Sunday (anonymous Gregorian algorithm, valid for every Gregorian year). */
    fun easterSunday(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(year, month, day)
    }

    fun lastMonday(year: Int, month: Int): LocalDate =
        LocalDate.of(year, month, 1).with(TemporalAdjusters.lastInMonth(DayOfWeek.MONDAY))

    /** Every law-fixed holiday of [year], provisional and sourceless. */
    fun forYear(year: Int): List<Holiday> = rules.map { r ->
        val date = r.dateFor(year)
        Holiday(
            id = "$ID_PREFIX$date-${r.key}", date = date, name = r.name, filipinoName = null,
            category = r.category, scope = GeographicScope.NATIONAL, areaIds = listOf("PH"), areaNames = emptyList(),
            proclamationNumber = "", status = VerificationStatus.PENDING_VERIFICATION, source = null, statutoryBasis = BASIS,
        )
    }

    /**
     * Law-fixed holidays for [years] that the signed data does not already cover. A holiday counts as covered when a
     * nationwide signed record in that year has the same date or the same name, cancelled or not (a cancellation
     * must not be resurrected). Holidays that are only local to some area never cover a national one.
     */
    fun supplement(signed: List<Holiday>, years: IntRange): List<Holiday> {
        val nationalByYear = signed.filter { it.scope == GeographicScope.NATIONAL }.groupBy { it.date.year }
        return years.flatMap { year ->
            val existing = nationalByYear[year].orEmpty()
            val generatedForYear = forYear(year)
            rules.mapIndexedNotNull { index, rule ->
                val generated = generatedForYear[index]
                val covered = existing.any { it.date == generated.date || rule.signedName.containsMatchIn(it.name) }
                generated.takeUnless { covered }
            }
        }
    }
}
