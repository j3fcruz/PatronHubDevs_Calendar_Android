package com.patronhubdevs.calendar

import android.app.Application
import com.patronhubdevs.calendar.work.HolidayStartup
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PatronHubApp : Application() {
    @Inject lateinit var holidayStartup: HolidayStartup

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // Install the bundled dataset (through the trust gate), then plan background sync. Never blocks startup.
        appScope.launch { holidayStartup.onAppStart() }
    }
}
