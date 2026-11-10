package com.patronhubdevs.calendar.domain.events

enum class EventError {
    TITLE_BLANK,
    TITLE_TOO_LONG,
    END_BEFORE_START,
    DESCRIPTION_TOO_LONG,
    LOCATION_TOO_LONG,
}

object EventValidator {
    const val MAX_TITLE = 200
    const val MAX_DESCRIPTION = 5_000
    const val MAX_LOCATION = 300

    fun validate(draft: EventDraft): Set<EventError> {
        val errors = linkedSetOf<EventError>()
        val title = draft.title.trim()
        if (title.isEmpty()) errors += EventError.TITLE_BLANK
        if (title.length > MAX_TITLE) errors += EventError.TITLE_TOO_LONG
        if (draft.description.length > MAX_DESCRIPTION) errors += EventError.DESCRIPTION_TOO_LONG
        if (draft.location.length > MAX_LOCATION) errors += EventError.LOCATION_TOO_LONG

        val endsBeforeStart = when (val t = draft.toEventTime()) {
            is EventTime.AllDay -> t.endDate.isBefore(t.startDate)
            is EventTime.Timed -> t.end.isBefore(t.start)
        }
        if (endsBeforeStart) errors += EventError.END_BEFORE_START
        return errors
    }
}
