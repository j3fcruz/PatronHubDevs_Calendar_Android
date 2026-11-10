package com.patronhubdevs.calendar.domain.events

import com.patronhubdevs.calendar.domain.calendar.DateRange
import kotlinx.coroutines.flow.Flow
import java.time.ZoneId

interface EventRepository {
    /** Emits every event that overlaps [range] when the range is interpreted in [zone]. */
    fun observeEventsInRange(range: DateRange, zone: ZoneId): Flow<List<Event>>
    suspend fun getEvent(id: String): Event?
    suspend fun upsert(event: Event)
    suspend fun delete(id: String)
}
