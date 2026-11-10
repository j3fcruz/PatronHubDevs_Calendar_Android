package com.patronhubdevs.calendar.domain.events

import com.patronhubdevs.calendar.core.common.IdGenerator
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.calendar.DEFAULT_CALENDAR_ID
import com.patronhubdevs.calendar.domain.calendar.DateRange
import kotlinx.coroutines.flow.Flow
import java.time.ZoneId

class ObserveEventsInRangeUseCase(private val repository: EventRepository) {
    operator fun invoke(range: DateRange, zone: ZoneId): Flow<List<Event>> =
        repository.observeEventsInRange(range, zone)
}

class GetEventUseCase(private val repository: EventRepository) {
    suspend operator fun invoke(id: String): Event? = repository.getEvent(id)
}

class DeleteEventUseCase(private val repository: EventRepository) {
    suspend operator fun invoke(id: String) = repository.delete(id)
}

sealed interface SaveEventResult {
    data class Success(val eventId: String) : SaveEventResult
    data class Invalid(val errors: Set<EventError>) : SaveEventResult
    data object NotFound : SaveEventResult
}

class SaveEventUseCase(
    private val repository: EventRepository,
    private val timeProvider: TimeProvider,
    private val ids: IdGenerator,
) {
    /** Creates a new event, or updates [existingId] while preserving its calendar and creation time. */
    suspend operator fun invoke(draft: EventDraft, existingId: String? = null): SaveEventResult {
        val errors = EventValidator.validate(draft)
        if (errors.isNotEmpty()) return SaveEventResult.Invalid(errors)

        val existing = if (existingId != null) {
            repository.getEvent(existingId) ?: return SaveEventResult.NotFound
        } else {
            null
        }
        val now = timeProvider.now()
        val event = Event(
            id = existing?.id ?: ids.newId(),
            calendarId = existing?.calendarId ?: DEFAULT_CALENDAR_ID,
            title = draft.title.trim(),
            description = draft.description.trim().ifEmpty { null },
            location = draft.location.trim().ifEmpty { null },
            colorArgb = draft.colorArgb,
            time = draft.toEventTime(),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        )
        repository.upsert(event)
        return SaveEventResult.Success(event.id)
    }
}
