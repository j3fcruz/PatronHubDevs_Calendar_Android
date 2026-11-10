package com.patronhubdevs.calendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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

@Dao
interface HolidayDao {
    @Query("SELECT * FROM holidays WHERE date >= :first AND date <= :last ORDER BY date, officialName")
    fun observeBetween(first: LocalDate, last: LocalDate): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM geographic_areas ORDER BY scope, name")
    fun observeAreas(): Flow<List<GeographicAreaEntity>>

    @Query("SELECT * FROM holiday_areas WHERE holidayId = :holidayId")
    suspend fun getAreasForHoliday(holidayId: String): List<HolidayAreaEntity>

    @Query("SELECT * FROM holiday_sources WHERE id = :id")
    suspend fun getSource(id: String): HolidaySourceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSources(sources: List<HolidaySourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAreas(areas: List<GeographicAreaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolidays(holidays: List<HolidayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolidayAreas(links: List<HolidayAreaEntity>)

    @Insert
    suspend fun insertHistory(entry: HolidayChangeHistoryEntity)

    @Query("SELECT * FROM holiday_change_history WHERE holidayId = :holidayId ORDER BY changedAt DESC")
    suspend fun historyFor(holidayId: String): List<HolidayChangeHistoryEntity>
}

@Dao
interface SyncStateDao {
    @Query("SELECT * FROM sync_state WHERE feedId = :feedId")
    suspend fun get(feedId: String): SyncStateEntity?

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
