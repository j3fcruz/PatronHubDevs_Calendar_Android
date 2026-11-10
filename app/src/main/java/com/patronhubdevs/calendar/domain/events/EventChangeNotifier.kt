package com.patronhubdevs.calendar.domain.events

/** Called after events are written so dependent surfaces (home-screen widgets) can refresh. */
interface EventChangeNotifier {
    suspend fun onEventsChanged()

    companion object {
        val NONE: EventChangeNotifier = object : EventChangeNotifier {
            override suspend fun onEventsChanged() = Unit
        }
    }
}
