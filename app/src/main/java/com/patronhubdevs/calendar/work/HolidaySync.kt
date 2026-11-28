package com.patronhubdevs.calendar.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.data.holidays.HolidayBootstrapper
import com.patronhubdevs.calendar.data.holidays.HolidaySyncService
import com.patronhubdevs.calendar.data.holidays.RoomSyncStateStore
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository
import com.patronhubdevs.calendar.domain.holidays.SyncOutcome
import com.patronhubdevs.calendar.domain.holidays.SyncPlan
import com.patronhubdevs.calendar.domain.holidays.SyncPolicy
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HolidaySyncScheduler @Inject constructor(@ApplicationContext private val context: Context) {
    private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /** Applies a [SyncPlan]: a periodic job at the planned interval, plus an immediate check when the data is stale. */
    fun apply(plan: SyncPlan) {
        val wm = WorkManager.getInstance(context)
        if (!plan.enabled) {
            wm.cancelUniqueWork(PERIODIC)
            return
        }
        val periodic = PeriodicWorkRequestBuilder<HolidaySyncWorker>(plan.intervalHours, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.UPDATE, periodic)
        if (plan.runNow) syncNow()
    }

    /** Manual refresh. KEEP: tapping repeatedly does not queue duplicates. */
    fun syncNow() {
        val once = OneTimeWorkRequestBuilder<HolidaySyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(ONCE, ExistingWorkPolicy.KEEP, once)
    }

    companion object {
        const val PERIODIC = "holiday-sync-periodic"
        const val ONCE = "holiday-sync-now"
    }
}

/** App-start routine: install the bundled dataset through the trust gate, then plan background checks. */
@Singleton
class HolidayStartup @Inject constructor(
    private val bootstrapper: HolidayBootstrapper,
    private val scheduler: HolidaySyncScheduler,
    private val repository: HolidayRepository,
    private val syncService: HolidaySyncService,
    private val store: RoomSyncStateStore,
    private val timeProvider: TimeProvider,
) {
    suspend fun onAppStart() {
        bootstrapper.installBundledDataset()
        reschedule()
    }

    suspend fun reschedule() {
        val holidays = repository.observeSignedHolidays().first() // signed data only: generated holidays must not hide a missing proclamation
        val lastSuccess = store.load().lastSuccessAt
        val coverageTo = holidays.maxOfOrNull { it.date }?.let { LocalDate.of(it.year, 12, 31) }
        scheduler.apply(
            SyncPolicy.plan(syncService.isConfigured, lastSuccess, timeProvider.now(), holidays, coverageTo, timeProvider.today()),
        )
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface HolidaySyncEntryPoint {
    fun syncService(): HolidaySyncService
    fun startup(): HolidayStartup
}

class HolidaySyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val entry = EntryPointAccessors.fromApplication(applicationContext, HolidaySyncEntryPoint::class.java)
        val outcome = entry.syncService().sync()
        runCatching { entry.startup().reschedule() } // the right interval can change after an update (e.g. Eid now known)
        return when (outcome) {
            is SyncOutcome.Unavailable -> if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.success()
            else -> Result.success() // updated / up to date / refused: keep the periodic schedule; the cache is untouched
        }
    }

    private companion object {
        const val MAX_RETRIES = 4
    }
}
