package com.patronhubdevs.calendar.domain.holidays

import kotlinx.coroutines.flow.Flow
import java.time.Instant

data class HolidayArea(val id: String, val name: String, val scope: GeographicScope)

data class HolidayChange(
    val type: String,
    val changedAt: Instant,
    val datasetVersion: String,
    val previousJson: String?,
    val newJson: String?,
)

data class HolidayDatasetInfo(
    val version: String,
    val channel: String?,
    val sha256: String?,
    val importedAt: Instant?,
    val lastCheckedAt: Instant? = null,
    val lastAttemptAt: Instant? = null,
    val lastError: String? = null,
)

/** Read side of the holiday data: holidays with their sources, change history and dataset info. */
interface HolidayRepository {
    /** Signed holidays plus provisional law-fixed holidays for years the signed data does not cover. For display. */
    fun observeHolidays(): Flow<List<Holiday>>

    /** Signed dataset records only. Sync scheduling must use this, never the generated provisional holidays. */
    fun observeSignedHolidays(): Flow<List<Holiday>> = observeHolidays()
    fun observeHoliday(id: String): Flow<Holiday?>
    fun observeHistory(id: String): Flow<List<HolidayChange>>
    fun observeAreas(): Flow<List<HolidayArea>>
    fun observeDatasetInfo(): Flow<HolidayDatasetInfo?>
}
