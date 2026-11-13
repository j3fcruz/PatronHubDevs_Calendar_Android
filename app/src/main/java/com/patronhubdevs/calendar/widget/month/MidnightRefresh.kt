package com.patronhubdevs.calendar.widget.month

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.patronhubdevs.calendar.domain.calendar.NextMidnight
import dagger.hilt.android.EntryPointAccessors
import java.util.concurrent.TimeUnit

/**
 * Keeps the widget's "today" correct across midnight. One unique work item sleeps until the next local
 * midnight (in the app's zone, the same zone the widget uses for "today"), refreshes the widget, and
 * schedules the next one. It stops by itself when no widget is placed any more.
 */
object MidnightRefresh {
    const val WORK_NAME = "month-widget-midnight"

    fun schedule(context: Context, policy: ExistingWorkPolicy) {
        val time = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java).timeProvider()
        val request = OneTimeWorkRequestBuilder<MidnightRefreshWorker>()
            .setInitialDelay(NextMidnight.delayMillis(time.now(), time.zone()), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(WORK_NAME, policy, request)
    }
}

class MidnightRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        MonthWidget().updateAll(applicationContext)
        val stillPlaced = GlanceAppWidgetManager(applicationContext).getGlanceIds(MonthWidget::class.java).isNotEmpty()
        if (stillPlaced) MidnightRefresh.schedule(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE)
        return Result.success()
    }
}
