package com.patronhubdevs.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.patronhubdevs.calendar.data.local.entity.CalendarEntity
import com.patronhubdevs.calendar.data.local.entity.EventRecurrenceEntity
import com.patronhubdevs.calendar.data.local.entity.GeographicAreaEntity
import com.patronhubdevs.calendar.data.local.entity.HolidayAreaEntity
import com.patronhubdevs.calendar.data.local.entity.HolidayChangeHistoryEntity
import com.patronhubdevs.calendar.data.local.entity.HolidayEntity
import com.patronhubdevs.calendar.data.local.entity.HolidaySourceEntity
import com.patronhubdevs.calendar.data.local.entity.NoteEntity
import com.patronhubdevs.calendar.data.local.entity.ReminderEntity
import com.patronhubdevs.calendar.data.local.entity.SyncStateEntity
import com.patronhubdevs.calendar.data.local.entity.TaskEntity
import com.patronhubdevs.calendar.data.local.entity.UserPreferenceEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendars ORDER BY isDefault DESC, name COLLATE NOCASE")
    fun observeAll(): Flow<List<CalendarEntity>>

    @Query("SELECT * FROM calendars WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefault(): CalendarEntity?

    @Upsert
    suspend fun upsert(calendar: CalendarEntity)
}

@Dao
interface EventRecurrenceDao {
    @Query("SELECT * FROM event_recurrences WHERE eventId = :eventId")
    suspend fun getForEvent(eventId: String): EventRecurrenceEntity?

    @Upsert
    suspend fun upsert(recurrence: EventRecurrenceEntity)

    @Query("DELETE FROM event_recurrences WHERE eventId = :eventId")
    suspend fun deleteForEvent(eventId: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE eventId = :eventId ORDER BY offsetMinutes")
    suspend fun getForEvent(eventId: String): List<ReminderEntity>

    @Upsert
    suspend fun upsert(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted, dueDate IS NULL, dueDate, priority DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Upsert
    suspend fun upsert(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query(
        "SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' ORDER BY updatedAt DESC",
    )
    fun search(query: String): Flow<List<NoteEntity>>

    @Upsert
    suspend fun upsert(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

/** Projection used to rebuild history keys without loading whole rows. */
data class HistoryRow(val holidayId: String, val changeType: String, val newJson: String?)

@Dao
interface HolidayDao {
    @Query("SELECT * FROM holidays")
    fun observeAllHolidays(): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays")
    suspend fun getAllHolidays(): List<HolidayEntity>

    @Query("SELECT * FROM geographic_areas ORDER BY scope, name")
    fun observeAreas(): Flow<List<GeographicAreaEntity>>

    @Query("SELECT * FROM holiday_areas")
    fun observeAllHolidayAreas(): Flow<List<HolidayAreaEntity>>

    @Query("SELECT * FROM holiday_sources")
    fun observeAllSources(): Flow<List<HolidaySourceEntity>>

    @Query("SELECT * FROM holiday_change_history WHERE holidayId = :holidayId ORDER BY changedAt DESC, id DESC")
    fun observeHistory(holidayId: String): Flow<List<HolidayChangeHistoryEntity>>

    @Query("SELECT holidayId, changeType, newJson FROM holiday_change_history")
    suspend fun getHistoryRows(): List<HistoryRow>

    // @Upsert (not REPLACE): REPLACE deletes the row first and would null out holidays.sourceId via ON DELETE SET_NULL.
    @Upsert suspend fun upsertSources(sources: List<HolidaySourceEntity>)
    @Upsert suspend fun upsertAreas(areas: List<GeographicAreaEntity>)
    @Upsert suspend fun upsertHolidays(holidays: List<HolidayEntity>)

    @Query("DELETE FROM holiday_areas WHERE holidayId = :holidayId")
    suspend fun deleteAreaLinks(holidayId: String)

    @Insert suspend fun insertAreaLinks(links: List<HolidayAreaEntity>)

    /** Append-only: there is intentionally no update or delete for history. */
    @Insert suspend fun insertHistory(entries: List<HolidayChangeHistoryEntity>)
}

@Dao
interface SyncStateDao {
    @Query("SELECT * FROM sync_state WHERE feedId = :feedId")
    suspend fun get(feedId: String): SyncStateEntity?

    @Query("SELECT * FROM sync_state WHERE feedId = :feedId")
    fun observe(feedId: String): Flow<SyncStateEntity?>

    @Upsert
    suspend fun upsert(state: SyncStateEntity)
}

@Dao
interface UserPreferenceDao {
    @Query("SELECT * FROM user_preferences WHERE name = :name")
    suspend fun get(name: String): UserPreferenceEntity?

    @Query("SELECT * FROM user_preferences")
    fun observeAll(): Flow<List<UserPreferenceEntity>>

    @Upsert
    suspend fun upsert(preference: UserPreferenceEntity)
}
