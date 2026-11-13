package com.patronhubdevs.calendar.data.holidays

import android.content.Context
import com.patronhubdevs.calendar.BuildConfig
import com.patronhubdevs.calendar.data.local.dao.SyncStateDao
import com.patronhubdevs.calendar.data.local.entity.SyncStateEntity
import com.patronhubdevs.calendar.domain.holidays.Channel
import com.patronhubdevs.calendar.domain.holidays.DatasetInstaller
import com.patronhubdevs.calendar.domain.holidays.DatasetVerifier
import com.patronhubdevs.calendar.domain.holidays.InstallResult
import com.patronhubdevs.calendar.domain.holidays.SyncState
import com.patronhubdevs.calendar.domain.holidays.SyncStateStore
import com.patronhubdevs.calendar.domain.holidays.TrustedDataset
import com.patronhubdevs.calendar.domain.holidays.TrustedKeys
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.FileNotFoundException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Builds the verifier from the public key(s) embedded in the APK (assets/holidays/public_key.txt). */
@Singleton
class HolidayVerifierFactory @Inject constructor(@ApplicationContext private val context: Context) {
    fun create(): DatasetVerifier? {
        val text = try {
            context.assets.open("holidays/public_key.txt").use { String(it.readBytes(), Charsets.UTF_8) }
        } catch (e: FileNotFoundException) {
            return null
        }
        val channels = if (BuildConfig.DEBUG) setOf(Channel.PRODUCTION, Channel.DEV) else setOf(Channel.PRODUCTION)
        return DatasetVerifier(TrustedKeys.parse(text), channels)
    }
}

@Singleton
class RoomSyncStateStore @Inject constructor(private val dao: SyncStateDao) : SyncStateStore {
    private fun blank() = SyncStateEntity(HolidayImporter.FEED_ID, null, null, null, null, null, null, null, null, null)

    override suspend fun load(): SyncState {
        val e = dao.get(HolidayImporter.FEED_ID) ?: return SyncState(null, null, null, null, null, null)
        return SyncState(e.etag, e.lastModified, e.datasetVersion, e.lastAttemptAt, e.lastSuccessAt, e.lastError)
    }

    override suspend fun recordAttempt(at: Instant, error: String?) {
        dao.upsert((dao.get(HolidayImporter.FEED_ID) ?: blank()).copy(lastAttemptAt = at, lastError = error))
    }

    override suspend fun recordSuccess(at: Instant, etag: String?, lastModified: String?) {
        dao.upsert(
            (dao.get(HolidayImporter.FEED_ID) ?: blank())
                .copy(etag = etag, lastModified = lastModified, lastAttemptAt = at, lastSuccessAt = at, lastError = null),
        )
    }
}

@Singleton
class RoomDatasetInstaller @Inject constructor(private val importer: HolidayImporter) : DatasetInstaller {
    override suspend fun install(trusted: TrustedDataset): InstallResult = when (val r = importer.import(trusted)) {
        is ImportResult.Imported -> InstallResult.Installed(r.version)
        is ImportResult.AlreadyCurrent -> InstallResult.AlreadyCurrent(r.version)
        is ImportResult.Rejected -> InstallResult.Rejected(r.reason)
    }
}
