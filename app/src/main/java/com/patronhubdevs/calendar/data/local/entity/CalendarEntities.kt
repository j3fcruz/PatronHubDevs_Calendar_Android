package com.patronhubdevs.calendar.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Entity(tableName = "calendars")
data class CalendarEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorArgb: Int,
    val isDefault: Boolean,
    val isVisible: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/**
 * One row per event. All-day events fill [startDate]/[endDate] (inclusive); timed events fill
 * [startInstant]/[endInstant]/[zoneId]. The unused group is NULL. [isAllDay] selects the group.
 */
@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = CalendarEntity::class,
            parentColumns = ["id"],
            childColumns = ["calendarId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("calendarId"),
        Index("startDate"),
        Index("endDate"),
        Index("startInstant"),
        Index("endInstant"),
    ],
)
data class EventEntity(
    @PrimaryKey val id: String,
    val calendarId: String,
    val title: String,
    val description: String?,
    val location: String?,
    val colorArgb: Int?,
    val isAllDay: Boolean,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val startInstant: Instant?,
    val endInstant: Instant?,
    val zoneId: ZoneId?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/**
 * Recurrence rule for an event, stored as a rule plus exceptions rather than expanded rows.
 * Schema only in Phase 1-2; the expansion engine arrives in the reminders/recurrence phase.
 */
@Entity(
    tableName = "event_recurrences",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["eventId"], unique = true)],
)
data class EventRecurrenceEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    /** RFC 5545 RRULE body, e.g. "FREQ=WEEKLY;BYDAY=MO,WE". */
    val rrule: String,
    val untilDate: LocalDate?,
    val occurrenceCount: Int?,
    /** Occurrence dates removed from the series. */
    val exceptionDates: List<LocalDate>,
)

/** A reminder belongs to exactly one of an event or a task. */
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("eventId"), Index("taskId"), Index("triggerAt")],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val eventId: String?,
    val taskId: String?,
    /** Minutes before the event/task time; null for an absolute reminder. */
    val offsetMinutes: Int?,
    val triggerAt: Instant?,
    val isEnabled: Boolean,
    val createdAt: Instant,
)
