package com.patronhubdevs.calendar.data.repository

import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.data.holidays.HolidayImporter
import com.patronhubdevs.calendar.data.local.dao.HolidayDao
import com.patronhubdevs.calendar.data.local.dao.SyncStateDao
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayArea
import com.patronhubdevs.calendar.domain.holidays.HolidayChange
import com.patronhubdevs.calendar.domain.holidays.HolidayDatasetInfo
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository
import com.patronhubdevs.calendar.domain.holidays.HolidaySource
import com.patronhubdevs.calendar.domain.holidays.StatutoryHolidays
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HolidayRepositoryImpl @Inject constructor(
    private val dao: HolidayDao,
    private val syncDao: SyncStateDao,
    private val timeProvider: TimeProvider,
) : HolidayRepository {

    override fun observeHolidays(): Flow<List<Holiday>> = observeSignedHolidays().map { signed ->
        val year = timeProvider.today().year
        signed + StatutoryHolidays.supplement(signed, (year - 1)..(year + STATUTORY_YEARS_AHEAD))
    }

    override fun observeSignedHolidays(): Flow<List<Holiday>> = combine(
        dao.observeAllHolidays(), dao.observeAllSources(), dao.observeAreas(), dao.observeAllHolidayAreas(),
    ) { holidays, sources, areas, links ->
        val sourceById = sources.associateBy { it.id }
        val areaById = areas.associateBy { it.id }
        val linksByHoliday = links.groupBy { it.holidayId }
        holidays.map { h ->
            val areaIds = linksByHoliday[h.id].orEmpty().map { it.areaId }.sorted()
            Holiday(
                id = h.id, date = h.date, name = h.officialName, filipinoName = h.filipinoName,
                category = h.category, scope = h.scope, areaIds = areaIds,
                areaNames = areaIds.mapNotNull { areaById[it]?.name },
                proclamationNumber = h.proclamationNumber ?: "", status = h.verificationStatus,
                source = h.sourceId?.let { sourceById[it] }?.let { s ->
                    HolidaySource(
                        id = s.id, documentId = s.documentId, title = s.title, issuingAuthority = s.issuingAuthority,
                        url = s.url, signedDate = s.signedDate, sha256 = s.sha256,
                        retrievedAtEpochMillis = s.retrievedAt?.toEpochMilli(),
                    )
                },
            )
        }
    }

    private companion object {
        /** Law-fixed holidays are generated from last year up to this many years ahead of today. */
        const val STATUTORY_YEARS_AHEAD = 5
    }

    override fun observeHoliday(id: String): Flow<Holiday?> = observeHolidays().map { list -> list.firstOrNull { it.id == id } }

    override fun observeHistory(id: String): Flow<List<HolidayChange>> = dao.observeHistory(id).map { rows ->
        rows.map { HolidayChange(it.changeType, it.changedAt, it.datasetVersion, it.previousJson, it.newJson) }
    }

    override fun observeAreas(): Flow<List<HolidayArea>> = dao.observeAreas().map { rows ->
        rows.map { HolidayArea(it.id, it.name, it.scope) }
    }

    override fun observeDatasetInfo(): Flow<HolidayDatasetInfo?> = syncDao.observe(HolidayImporter.FEED_ID).map { s ->
        s?.datasetVersion?.let { HolidayDatasetInfo(it, s.datasetChannel, s.datasetSha256, s.datasetInstalledAt, s.lastSuccessAt, s.lastAttemptAt, s.lastError) }
    }
}
