package com.patronhubdevs.calendar.data.repository

import com.patronhubdevs.calendar.data.local.entity.EventEntity
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventTime

internal fun Event.toEntity(): EventEntity {
    val t = time
    return EventEntity(
        id = id,
        calendarId = calendarId,
        title = title,
        description = description,
        location = location,
        colorArgb = colorArgb,
        isAllDay = t is EventTime.AllDay,
        startDate = (t as? EventTime.AllDay)?.startDate,
        endDate = (t as? EventTime.AllDay)?.endDate,
        startInstant = (t as? EventTime.Timed)?.start,
        endInstant = (t as? EventTime.Timed)?.end,
        zoneId = (t as? EventTime.Timed)?.zone,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

/** Returns null for a row whose time columns do not match [EventEntity.isAllDay] (corrupt/foreign data). */
internal fun EventEntity.toDomainOrNull(): Event? {
    val time: EventTime = if (isAllDay) {
        val s = startDate ?: return null
        val e = endDate ?: return null
        if (e.isBefore(s)) return null
        EventTime.AllDay(s, e)
    } else {
        val s = startInstant ?: return null
        val e = endInstant ?: return null
        val z = zoneId ?: return null
        if (e.isBefore(s)) return null
        EventTime.Timed(s, e, z)
    }
    return Event(
        id = id, calendarId = calendarId, title = title, description = description,
        location = location, colorArgb = colorArgb, time = time,
        createdAt = createdAt, updatedAt = updatedAt,
    )
}
