package com.patronhubdevs.calendar.work

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.patronhubdevs.calendar.data.holidays.HolidayImporter
import com.patronhubdevs.calendar.data.holidays.RoomSyncStateStore
import com.patronhubdevs.calendar.data.local.AppDatabase
import com.patronhubdevs.calendar.domain.holidays.SyncPlan
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.util.concurrent.TimeUnit

/** Instrumented: `./gradlew connectedDebugAndroidTest`. Not executed in the authoring sandbox. */
@RunWith(AndroidJUnit4::class)
class HolidaySyncAndroidTest {
    private lateinit var context: Context
    private lateinit var scheduler: HolidaySyncScheduler
    private lateinit var wm: WorkManager
    private lateinit var db: AppDatabase

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        wm = WorkManager.getInstance(context)
        scheduler = HolidaySyncScheduler(context)
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After fun tearDown() = db.close()

    private fun infos(name: String) = wm.getWorkInfosForUniqueWork(name).get()

    @Test fun periodicSyncIsScheduledWithTheNetworkConstraintAndPlannedInterval() {
        scheduler.apply(SyncPlan(enabled = true, intervalHours = 168, runNow = false))
        val info = infos(HolidaySyncScheduler.PERIODIC).single()
        assertEquals(WorkInfo.State.ENQUEUED, info.state)
        assertEquals(NetworkType.CONNECTED, info.constraints.requiredNetworkType)
        assertEquals(TimeUnit.HOURS.toMillis(168), info.periodicityInfo?.repeatIntervalMillis)
        assertTrue(infos(HolidaySyncScheduler.ONCE).isEmpty())
    }

    @Test fun rescheduleUpdatesTheIntervalWithoutDuplicatingTheWork() {
        scheduler.apply(SyncPlan(true, 168, false))
        scheduler.apply(SyncPlan(true, 24, false))
        val info = infos(HolidaySyncScheduler.PERIODIC).single()
        assertEquals(TimeUnit.HOURS.toMillis(24), info.periodicityInfo?.repeatIntervalMillis)
    }

    @Test fun staleDataTriggersAnImmediateCheckAndManualRefreshDoesNotQueueDuplicates() {
        scheduler.apply(SyncPlan(true, 168, runNow = true))
        scheduler.syncNow(); scheduler.syncNow()
        assertEquals(1, infos(HolidaySyncScheduler.ONCE).size)
    }

    @Test fun disabledPlanCancelsBackgroundSync() {
        scheduler.apply(SyncPlan(true, 168, false))
        scheduler.apply(SyncPlan(enabled = false, intervalHours = 168, runNow = false))
        assertTrue(infos(HolidaySyncScheduler.PERIODIC).all { it.state == WorkInfo.State.CANCELLED })
    }

    @Test fun failedAttemptKeepsTheEtagAndLastSuccessAndSuccessUpdatesThem() = runBlocking {
        val store = RoomSyncStateStore(db.syncStateDao())
        val t0 = Instant.parse("2026-11-01T00:00:00Z"); val t1 = Instant.parse("2026-11-08T00:00:00Z")
        store.recordSuccess(t0, "\"v1\"", null)
        store.recordAttempt(t1, "NETWORK")
        val after = store.load()
        assertEquals("\"v1\"", after.etag); assertEquals(t0, after.lastSuccessAt)
        assertEquals("NETWORK", after.lastError); assertEquals(t1, after.lastAttemptAt)
        store.recordSuccess(t1, "\"v2\"", "Mon")
        assertEquals("\"v2\"", store.load().etag); assertNull(store.load().lastError); assertEquals(t1, store.load().lastSuccessAt)
        assertEquals(HolidayImporter.FEED_ID, db.syncStateDao().get(HolidayImporter.FEED_ID)?.feedId)
    }
}
