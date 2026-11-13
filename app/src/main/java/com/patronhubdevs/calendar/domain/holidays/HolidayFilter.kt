package com.patronhubdevs.calendar.domain.holidays

import java.time.LocalDate

/** Holiday as shown by the UI, joined from the holiday, source and area tables. */
data class Holiday(
    val id: String,
    val date: LocalDate,
    val name: String,
    val filipinoName: String?,
    val category: HolidayCategory,
    val scope: GeographicScope,
    val areaIds: List<String>,
    val areaNames: List<String>,
    val proclamationNumber: String,
    val status: VerificationStatus,
    val source: HolidaySource?,
)

data class HolidaySource(
    val id: String,
    val documentId: String?,
    val title: String?,
    val issuingAuthority: String,
    val url: String?,
    val signedDate: LocalDate?,
    val sha256: String?,
    val retrievedAtEpochMillis: Long?,
)

/** [areaId] null = every area; [nationalOnly] narrows to nationwide holidays. */
data class HolidayFilter(
    val year: Int? = null,
    val categories: Set<HolidayCategory> = emptySet(),
    val areaId: String? = null,
    val nationalOnly: Boolean = false,
    val includeCancelled: Boolean = true,
    /** Derived display categories (Eid, local, provisional...). Empty = all. */
    val displayCategories: Set<HolidayDisplayCategory> = emptySet(),
)

object HolidayFilters {
    fun apply(all: List<Holiday>, f: HolidayFilter): List<Holiday> = all.filter { h ->
        (f.year == null || h.date.year == f.year) &&
            (f.categories.isEmpty() || h.category in f.categories) &&
            (f.displayCategories.isEmpty() || HolidayClassifier.displayCategory(h) in f.displayCategories) &&
            (f.areaId == null || f.areaId in h.areaIds) &&
            (!f.nationalOnly || h.scope == GeographicScope.NATIONAL) &&
            (f.includeCancelled || h.status != VerificationStatus.CANCELLED)
    }.sortedWith(compareBy({ it.date }, { it.name }))

    fun years(all: List<Holiday>): List<Int> = all.map { it.date.year }.distinct().sorted()

    fun hasRegional(all: List<Holiday>): Boolean = all.any { it.scope != GeographicScope.NATIONAL }
}
