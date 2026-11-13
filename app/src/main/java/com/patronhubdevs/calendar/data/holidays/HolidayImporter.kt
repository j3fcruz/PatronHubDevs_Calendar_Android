package com.patronhubdevs.calendar.data.holidays

import androidx.room.withTransaction
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.data.local.AppDatabase
import com.patronhubdevs.calendar.data.local.entity.GeographicAreaEntity
import com.patronhubdevs.calendar.data.local.entity.HolidayAreaEntity
import com.patronhubdevs.calendar.data.local.entity.HolidayChangeHistoryEntity
import com.patronhubdevs.calendar.data.local.entity.HolidayEntity
import com.patronhubdevs.calendar.data.local.entity.HolidaySourceEntity
import com.patronhubdevs.calendar.data.local.entity.SyncStateEntity
import com.patronhubdevs.calendar.domain.holidays.AreaRecord
import com.patronhubdevs.calendar.domain.holidays.DatasetVersioning
import com.patronhubdevs.calendar.domain.holidays.ExistingHoliday
import com.patronhubdevs.calendar.domain.holidays.HolidayImportPlanner
import com.patronhubdevs.calendar.domain.holidays.TrustedDataset
import com.patronhubdevs.calendar.domain.holidays.VersionDecision
import kotlinx.coroutines.CancellationException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ImportResult {
    data class Imported(val version: String, val added: Int, val changed: Int, val historyEntries: Int) : ImportResult
    data class AlreadyCurrent(val version: String) : ImportResult
    data class Rejected(val reason: String) : ImportResult
}

/**
 * Applies a [TrustedDataset] (the only input type; unverified data cannot reach this class) to Room.
 * Everything happens in ONE transaction: any failure rolls back and leaves the previous dataset intact.
 * Holidays absent from a newer dataset are kept, and history is append-only.
 */
@Singleton
class HolidayImporter @Inject constructor(
    private val db: AppDatabase,
    private val timeProvider: TimeProvider,
) {
    suspend fun import(trusted: TrustedDataset): ImportResult {
        val ds = trusted.dataset
        return try {
            db.withTransaction {
                val state = db.syncStateDao().get(FEED_ID)
                if (!DatasetVersioning.channelMayReplace(state?.datasetChannel, ds.release.channel)) {
                    return@withTransaction ImportResult.Rejected("a ${ds.release.channel.wire} dataset cannot replace an installed production dataset")
                }
                when (val decision = DatasetVersioning.decide(state?.datasetVersion, ds.meta.version)) {
                    is VersionDecision.Downgrade ->
                        ImportResult.Rejected("dataset ${ds.meta.version} is not newer than installed ${decision.installed}")
                    VersionDecision.AlreadyCurrent -> ImportResult.AlreadyCurrent(ds.meta.version)
                    VersionDecision.Install -> apply(trusted)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            recordFailure(e)
            ImportResult.Rejected("import failed and was rolled back (${e::class.simpleName})")
        }
    }

    private suspend fun apply(trusted: TrustedDataset): ImportResult {
        val ds = trusted.dataset
        val dao = db.holidayDao()
        val now = timeProvider.now()

        val state = db.syncStateDao().get(FEED_ID)
        val existing = dao.getAllHolidays().associate {
            it.id to ExistingHoliday(it.id, it.date, it.officialName, it.category, it.verificationStatus)
        }
        val historyKeys = dao.getHistoryRows()
            .mapNotNull { r -> r.newJson?.let { HolidayImportPlanner.keyFromStoredRow(r.holidayId, r.changeType, it) } }
            .toSet()
        val plan = HolidayImportPlanner.plan(ds, existing, historyKeys)

        dao.upsertSources(ds.sources.map {
            HolidaySourceEntity(
                id = it.id, issuingAuthority = it.issuingAuthority, documentId = "Proclamation No. ${it.number}, s. ${it.series}",
                url = it.url, publishedDate = null, retrievedAt = Instant.parse(it.retrievedAt),
                title = it.title, signedDate = it.signedDate, sha256 = it.sha256, retrievalMethod = it.retrievalMethod,
            )
        })
        dao.upsertAreas(parentsFirst(ds.areas).map {
            GeographicAreaEntity(it.id, it.scope, it.name, it.filipinoName, it.parentId)
        })
        dao.upsertHolidays(ds.holidays.map {
            HolidayEntity(
                id = it.id, date = it.date, officialName = it.name, filipinoName = it.filipinoName,
                category = it.category, scope = it.scope, verificationStatus = it.status,
                proclamationNumber = it.proclamationNumber, sourceId = it.sourceId,
                lastVerifiedAt = it.lastVerifiedAt?.let(Instant::parse), datasetVersion = ds.meta.version,
            )
        })
        for (h in ds.holidays) {
            dao.deleteAreaLinks(h.id)
            dao.insertAreaLinks(h.areaIds.map { HolidayAreaEntity(h.id, it) })
        }
        dao.insertHistory(plan.history.map {
            HolidayChangeHistoryEntity(
                holidayId = it.holidayId, changeType = it.changeType.name, previousJson = it.previousJson,
                newJson = it.newJson, datasetVersion = it.datasetVersion, changedAt = now,
            )
        })
        db.syncStateDao().upsert(
            SyncStateEntity(
                feedId = FEED_ID, datasetVersion = ds.meta.version, etag = null, lastModified = null,
                lastAttemptAt = now, lastSuccessAt = state?.lastSuccessAt, lastError = null,
                datasetSha256 = trusted.sha256, datasetChannel = ds.release.channel.wire, datasetInstalledAt = now,
            ),
        )
        return ImportResult.Imported(ds.meta.version, plan.addedHolidayIds.size, plan.changedHolidayIds.size, plan.history.size)
    }

    /** Outside the rolled-back transaction: remember that an attempt failed, never what the dataset contained. */
    private suspend fun recordFailure(e: Exception) {
        try {
            val dao = db.syncStateDao()
            val old = dao.get(FEED_ID)
            dao.upsert(
                (old ?: SyncStateEntity(FEED_ID, null, null, null, null, null, null, null, null, null))
                    .copy(lastAttemptAt = timeProvider.now(), lastError = e::class.simpleName),
            )
        } catch (ignored: Exception) {
            // best effort only
        }
    }

    private fun parentsFirst(areas: List<AreaRecord>): List<AreaRecord> {
        val byId = areas.associateBy { it.id }
        fun depth(a: AreaRecord): Int = if (a.parentId == null) 0 else 1 + depth(byId.getValue(a.parentId))
        return areas.sortedBy(::depth)
    }

    companion object {
        const val FEED_ID = "holidays"
    }
}
