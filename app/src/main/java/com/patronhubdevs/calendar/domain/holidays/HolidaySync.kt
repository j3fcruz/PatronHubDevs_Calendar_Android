package com.patronhubdevs.calendar.domain.holidays

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.Month

enum class FailureKind { NOT_CONFIGURED, INSECURE_URL, NETWORK, HTTP_ERROR, TOO_LARGE }

sealed interface FetchResult {
    class Fetched(val dataset: ByteArray, val signature: String, val etag: String?, val lastModified: String?) : FetchResult
    data object NotModified : FetchResult
    data class Failed(val kind: FailureKind) : FetchResult
}

/** Downloads the hosted dataset. Implementations must use HTTPS and must not interpret the content. */
interface HolidayDatasetFetcher {
    suspend fun fetch(ifNoneMatch: String?, ifModifiedSince: String?): FetchResult
}

data class SyncState(
    val etag: String?,
    val lastModified: String?,
    val datasetVersion: String?,
    val lastAttemptAt: Instant?,
    val lastSuccessAt: Instant?,
    val lastError: String?,
)

interface SyncStateStore {
    suspend fun load(): SyncState
    suspend fun recordAttempt(at: Instant, error: String?)
    /** Called only after a dataset was installed (or confirmed current): this is when the ETag becomes trustworthy. */
    suspend fun recordSuccess(at: Instant, etag: String?, lastModified: String?)
}

sealed interface InstallResult {
    data class Installed(val version: String) : InstallResult
    data class AlreadyCurrent(val version: String) : InstallResult
    data class Rejected(val reason: String) : InstallResult
}

interface DatasetInstaller {
    suspend fun install(trusted: TrustedDataset): InstallResult
}

sealed interface SyncOutcome {
    data class Updated(val version: String) : SyncOutcome
    data object UpToDate : SyncOutcome
    data object NotConfigured : SyncOutcome
    /** Transient (offline, server error): keep the cache, try again later. */
    data class Unavailable(val kind: FailureKind) : SyncOutcome
    /** The download was refused (bad signature/schema/downgrade...). Cache untouched; retrying will not help until the server changes. */
    data class Rejected(val reason: String) : SyncOutcome
}

/**
 * Orchestrates one sync. The cache is only ever changed by [DatasetInstaller] and only with a
 * [TrustedDataset]; every failure path leaves the installed data exactly as it was.
 */
class HolidaySyncer(
    private val fetcher: HolidayDatasetFetcher,
    private val verifier: DatasetVerifier,
    private val installer: DatasetInstaller,
    private val store: SyncStateStore,
    private val now: () -> Instant,
) {
    suspend fun sync(): SyncOutcome {
        val state = store.load()
        return when (val result = fetcher.fetch(state.etag, state.lastModified)) {
            is FetchResult.Failed -> {
                if (result.kind == FailureKind.NOT_CONFIGURED) return SyncOutcome.NotConfigured
                store.recordAttempt(now(), result.kind.name)
                SyncOutcome.Unavailable(result.kind)
            }
            FetchResult.NotModified -> {
                store.recordSuccess(now(), state.etag, state.lastModified) // checked and still current
                SyncOutcome.UpToDate
            }
            is FetchResult.Fetched -> {
                val trusted = try {
                    verifier.verify(result.dataset, result.signature)
                } catch (e: DatasetRejection) {
                    store.recordAttempt(now(), "REJECTED_" + e::class.simpleName)
                    return SyncOutcome.Rejected(e.message ?: "rejected")
                }
                when (val installed = installer.install(trusted)) {
                    is InstallResult.Installed -> {
                        store.recordSuccess(now(), result.etag, result.lastModified)
                        SyncOutcome.Updated(installed.version)
                    }
                    is InstallResult.AlreadyCurrent -> {
                        store.recordSuccess(now(), result.etag, result.lastModified)
                        SyncOutcome.UpToDate
                    }
                    is InstallResult.Rejected -> {
                        store.recordAttempt(now(), "INSTALL_REJECTED")
                        SyncOutcome.Rejected(installed.reason)
                    }
                }
            }
        }
    }
}

data class SyncPlan(val enabled: Boolean, val intervalHours: Long, val runNow: Boolean)

object SyncPolicy {
    const val NORMAL_HOURS = 24L * 7
    const val FAST_HOURS = 24L
    const val STALE_AFTER_DAYS = 7L

    fun isStale(lastSuccess: Instant?, now: Instant): Boolean =
        lastSuccess == null || Duration.between(lastSuccess, now) >= Duration.ofDays(STALE_AFTER_DAYS)

    /**
     * Poll daily (cheap thanks to ETag/304) when something official may be about to appear:
     *  - from August, if next year's holiday proclamation is not in the data yet (it has been issued in early September), or
     *  - if this year's Eid'l Fitr or Eid'l Adha is not in the data yet (each is proclaimed separately, shortly before the date).
     */
    fun needsFastChecks(holidays: List<Holiday>, coverageTo: LocalDate?, today: LocalDate): Boolean {
        val nextYearMissing = (coverageTo == null || coverageTo.year < today.year + 1) && today.month >= Month.AUGUST
        val live = holidays.filter { it.status != VerificationStatus.CANCELLED && it.date.year == today.year }
        val kinds = live.map(HolidayClassifier::displayCategory).toSet()
        val eidMissing = HolidayDisplayCategory.EID_AL_FITR !in kinds || HolidayDisplayCategory.EID_AL_ADHA !in kinds
        return nextYearMissing || eidMissing
    }

    fun plan(
        configured: Boolean, lastSuccess: Instant?, now: Instant,
        holidays: List<Holiday>, coverageTo: LocalDate?, today: LocalDate,
    ): SyncPlan = SyncPlan(
        enabled = configured,
        intervalHours = if (needsFastChecks(holidays, coverageTo, today)) FAST_HOURS else NORMAL_HOURS,
        runNow = configured && isStale(lastSuccess, now),
    )
}
