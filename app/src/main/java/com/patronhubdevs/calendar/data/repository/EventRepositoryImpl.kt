package com.patronhubdevs.calendar.data.repository

import android.util.Log
import com.patronhubdevs.calendar.data.local.dao.EventDao
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventChangeNotifier
import com.patronhubdevs.calendar.domain.events.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val dao: EventDao,
    private val changeNotifier: EventChangeNotifier = EventChangeNotifier.NONE,
) : EventRepository {

    override fun observeEventsInRange(range: DateRange, zone: ZoneId): Flow<List<Event>> {
        val (windowStart, windowEnd) = range.toInstants(zone)
        return dao.observeOverlapping(range.start, range.endInclusive, windowStart, windowEnd)
            .map { rows -> rows.mapNotNull(::toDomainLogged) }
    }

    override suspend fun getEvent(id: String): Event? = dao.getById(id)?.let(::toDomainLogged)

    override suspend fun upsert(event: Event) {
        dao.upsert(event.toEntity())
        changeNotifier.onEventsChanged()
    }

    override suspend fun delete(id: String) {
        dao.deleteById(id)
        changeNotifier.onEventsChanged()
    }

    // Logs only the row id, never titles or other user content.
    private fun toDomainLogged(row: com.patronhubdevs.calendar.data.local.entity.EventEntity): Event? =
        row.toDomainOrNull().also { if (it == null) Log.w(TAG, "Skipping malformed event row ${row.id}") }

    private companion object {
        const val TAG = "EventRepository"
    }
}
