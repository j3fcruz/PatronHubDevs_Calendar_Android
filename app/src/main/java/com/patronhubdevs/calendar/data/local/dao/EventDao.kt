package com.patronhubdevs.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.patronhubdevs.calendar.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Dao
interface EventDao {

    /**
     * Events overlapping a date window. All-day events are matched on their dates; timed events
     * on their instants. The caller derives [windowStart]/[windowEnd] from the display zone.
     * Timed events use `endInstant >= windowStart` so zero-length events are not dropped.
     */
    @Query(
        """
        SELECT * FROM events
        WHERE (isAllDay = 1 AND startDate <= :lastDate AND endDate >= :firstDate)
           OR (isAllDay = 0 AND startInstant < :windowEnd AND endInstant >= :windowStart)
        ORDER BY isAllDay DESC, startInstant ASC, title COLLATE NOCASE ASC
        """,
    )
    fun observeOverlapping(
        firstDate: LocalDate,
        lastDate: LocalDate,
        windowStart: Instant,
        windowEnd: Instant,
    ): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: String): EventEntity?

    @Query("SELECT * FROM events WHERE id = :id")
    fun observeById(id: String): Flow<EventEntity?>

    @Upsert
    suspend fun upsert(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
