package com.patronhubdevs.calendar.domain.holidays

import com.patronhubdevs.calendar.domain.calendar.DateRange
import java.time.LocalDate

/**
 * What the user sees. The signed dataset keeps the LEGAL classification (HolidayCategory); this derived
 * view adds Eid, local and provisional so verified data never has to be rewritten.
 */
enum class HolidayDisplayCategory {
    REGULAR_HOLIDAY, SPECIAL_NON_WORKING, SPECIAL_WORKING, EID_AL_FITR, EID_AL_ADHA, LOCAL_HOLIDAY, PROVISIONAL_HOLIDAY
}

object HolidayClassifier {
    // Matches the names used in the proclamations: "Eid'l Fitr", "Eid'l Adha", also "Eidul ..." and "Eid al-...".
    private val FITR = Regex("eid\\W*(?:a?u?l)?\\W*fitr", RegexOption.IGNORE_CASE)
    private val ADHA = Regex("eid\\W*(?:a?u?l)?\\W*adha", RegexOption.IGNORE_CASE)

    /** Precedence: unconfirmed beats everything (it must never look official), then scope, then Eid, then legal class. */
    fun displayCategory(h: Holiday): HolidayDisplayCategory = when {
        h.status == VerificationStatus.PENDING_VERIFICATION -> HolidayDisplayCategory.PROVISIONAL_HOLIDAY
        h.scope != GeographicScope.NATIONAL -> HolidayDisplayCategory.LOCAL_HOLIDAY
        FITR.containsMatchIn(h.name) -> HolidayDisplayCategory.EID_AL_FITR
        ADHA.containsMatchIn(h.name) -> HolidayDisplayCategory.EID_AL_ADHA
        else -> when (h.category) {
            HolidayCategory.REGULAR -> HolidayDisplayCategory.REGULAR_HOLIDAY
            HolidayCategory.SPECIAL_NON_WORKING, HolidayCategory.ADDITIONAL_SPECIAL_NON_WORKING -> HolidayDisplayCategory.SPECIAL_NON_WORKING
            HolidayCategory.SPECIAL_WORKING -> HolidayDisplayCategory.SPECIAL_WORKING
        }
    }

    /** A special WORKING day is a normal working day: it must never be styled or counted as a day off. */
    fun isNonWorking(h: Holiday): Boolean = h.status != VerificationStatus.CANCELLED && h.category != HolidayCategory.SPECIAL_WORKING
}

object HolidayDayMapper {
    val ALL_CATEGORIES: Set<HolidayDisplayCategory> = HolidayDisplayCategory.entries.toSet()

    /**
     * Holidays per calendar date (LocalDate only, never an instant). Cancelled holidays are not drawn on the
     * calendar. Several holidays on one date are all kept: non-working first, then by name.
     */
    fun byDate(
        all: List<Holiday>,
        range: DateRange,
        visible: Set<HolidayDisplayCategory> = ALL_CATEGORIES,
    ): Map<LocalDate, List<Holiday>> =
        all.asSequence()
            .filter { it.status != VerificationStatus.CANCELLED && it.date in range && HolidayClassifier.displayCategory(it) in visible }
            .groupBy { it.date }
            .mapValues { (_, list) -> list.sortedWith(compareBy({ !HolidayClassifier.isNonWorking(it) }, { it.name }, { it.id })) }
}

/** Filipino name when one exists and the UI language is Filipino; otherwise the official English name. */
fun Holiday.nameFor(language: String): String =
    if ((language == "fil" || language == "tl") && !filipinoName.isNullOrBlank()) filipinoName else name
