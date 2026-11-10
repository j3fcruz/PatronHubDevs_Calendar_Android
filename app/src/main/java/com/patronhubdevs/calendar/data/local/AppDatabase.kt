package com.patronhubdevs.calendar.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.patronhubdevs.calendar.data.local.dao.CalendarDao
import com.patronhubdevs.calendar.data.local.dao.EventDao
import com.patronhubdevs.calendar.data.local.dao.EventRecurrenceDao
import com.patronhubdevs.calendar.data.local.dao.HolidayDao
import com.patronhubdevs.calendar.data.local.dao.NoteDao
import com.patronhubdevs.calendar.data.local.dao.ReminderDao
import com.patronhubdevs.calendar.data.local.dao.SyncStateDao
import com.patronhubdevs.calendar.data.local.dao.TaskDao
import com.patronhubdevs.calendar.data.local.dao.UserPreferenceDao
import com.patronhubdevs.calendar.data.local.entity.CalendarEntity
import com.patronhubdevs.calendar.data.local.entity.EventEntity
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
import com.patronhubdevs.calendar.domain.calendar.DEFAULT_CALENDAR_ID

@Database(
    entities = [
        CalendarEntity::class,
        EventEntity::class,
        EventRecurrenceEntity::class,
        ReminderEntity::class,
        TaskEntity::class,
        NoteEntity::class,
        HolidayEntity::class,
        HolidayAreaEntity::class,
        GeographicAreaEntity::class,
        HolidaySourceEntity::class,
        SyncStateEntity::class,
        HolidayChangeHistoryEntity::class,
        UserPreferenceEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun calendarDao(): CalendarDao
    abstract fun eventDao(): EventDao
    abstract fun eventRecurrenceDao(): EventRecurrenceDao
    abstract fun reminderDao(): ReminderDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun holidayDao(): HolidayDao
    abstract fun syncStateDao(): SyncStateDao
    abstract fun userPreferenceDao(): UserPreferenceDao

    companion object {
        const val NAME = "patronhub_calendar.db"
    }
}

/** Seeds the single local calendar that new events belong to. Runs once, at database creation. */
object DefaultCalendarSeeder : RoomDatabase.Callback() {
    private const val DEFAULT_COLOR_ARGB = 0xFF1A5FB4L

    override fun onCreate(db: SupportSQLiteDatabase) {
        val now = System.currentTimeMillis()
        db.execSQL(
            "INSERT OR IGNORE INTO calendars " +
                "(id, name, colorArgb, isDefault, isVisible, createdAt, updatedAt) " +
                "VALUES ('$DEFAULT_CALENDAR_ID', 'Personal', ${DEFAULT_COLOR_ARGB.toInt()}, 1, 1, $now, $now)",
        )
    }
}
