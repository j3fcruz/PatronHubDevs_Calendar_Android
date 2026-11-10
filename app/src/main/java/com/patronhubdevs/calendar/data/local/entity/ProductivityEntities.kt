package com.patronhubdevs.calendar.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "tasks",
    indices = [Index("dueDate"), Index("isCompleted")],
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val details: String?,
    val dueDate: LocalDate?,
    /** 0 = none, 1 = low, 2 = medium, 3 = high. */
    val priority: Int,
    val isCompleted: Boolean,
    val completedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("eventId"), Index("linkedDate")],
)
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val linkedDate: LocalDate?,
    val eventId: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)
