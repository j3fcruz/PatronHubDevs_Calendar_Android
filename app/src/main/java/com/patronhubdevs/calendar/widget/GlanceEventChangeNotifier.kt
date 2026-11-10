package com.patronhubdevs.calendar.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.patronhubdevs.calendar.domain.events.EventChangeNotifier
import com.patronhubdevs.calendar.widget.month.MonthWidget
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlanceEventChangeNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : EventChangeNotifier {
    override suspend fun onEventsChanged() {
        try {
            MonthWidget().updateAll(context) // no-op when no widget is placed
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // A failed widget refresh must never fail saving an event.
        }
    }
}
