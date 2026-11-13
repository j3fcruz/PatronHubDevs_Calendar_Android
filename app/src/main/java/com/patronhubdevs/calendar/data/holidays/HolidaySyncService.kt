package com.patronhubdevs.calendar.data.holidays

import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.holidays.HolidaySyncer
import com.patronhubdevs.calendar.domain.holidays.SyncOutcome
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HolidaySyncService @Inject constructor(
    private val fetcher: HttpsHolidayFetcher,
    private val verifierFactory: HolidayVerifierFactory,
    private val installer: RoomDatasetInstaller,
    private val store: RoomSyncStateStore,
    private val timeProvider: TimeProvider,
) {
    val isConfigured: Boolean get() = fetcher.isConfigured

    suspend fun sync(): SyncOutcome {
        val verifier = verifierFactory.create() ?: return SyncOutcome.Rejected("no trusted public key is bundled in this build")
        return HolidaySyncer(fetcher, verifier, installer, store) { timeProvider.now() }.sync()
    }
}
