package com.patronhubdevs.calendar.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.patronhubdevs.calendar.`data`.local.dao.CalendarDao
import com.patronhubdevs.calendar.`data`.local.dao.CalendarDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.EventDao
import com.patronhubdevs.calendar.`data`.local.dao.EventDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.EventRecurrenceDao
import com.patronhubdevs.calendar.`data`.local.dao.EventRecurrenceDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.HolidayDao
import com.patronhubdevs.calendar.`data`.local.dao.HolidayDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.NoteDao
import com.patronhubdevs.calendar.`data`.local.dao.NoteDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.ReminderDao
import com.patronhubdevs.calendar.`data`.local.dao.ReminderDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.SyncStateDao
import com.patronhubdevs.calendar.`data`.local.dao.SyncStateDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.TaskDao
import com.patronhubdevs.calendar.`data`.local.dao.TaskDao_Impl
import com.patronhubdevs.calendar.`data`.local.dao.UserPreferenceDao
import com.patronhubdevs.calendar.`data`.local.dao.UserPreferenceDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _calendarDao: Lazy<CalendarDao> = lazy {
    CalendarDao_Impl(this)
  }

  private val _eventDao: Lazy<EventDao> = lazy {
    EventDao_Impl(this)
  }

  private val _eventRecurrenceDao: Lazy<EventRecurrenceDao> = lazy {
    EventRecurrenceDao_Impl(this)
  }

  private val _reminderDao: Lazy<ReminderDao> = lazy {
    ReminderDao_Impl(this)
  }

  private val _taskDao: Lazy<TaskDao> = lazy {
    TaskDao_Impl(this)
  }

  private val _noteDao: Lazy<NoteDao> = lazy {
    NoteDao_Impl(this)
  }

  private val _holidayDao: Lazy<HolidayDao> = lazy {
    HolidayDao_Impl(this)
  }

  private val _syncStateDao: Lazy<SyncStateDao> = lazy {
    SyncStateDao_Impl(this)
  }

  private val _userPreferenceDao: Lazy<UserPreferenceDao> = lazy {
    UserPreferenceDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(3,
        "3c17d3cd0fd1ccd9e7a7dd7bcf7e3e1c", "03ad2224706cb130a25fb931772a35ab") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `calendars` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `colorArgb` INTEGER NOT NULL, `isDefault` INTEGER NOT NULL, `isVisible` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `events` (`id` TEXT NOT NULL, `calendarId` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT, `location` TEXT, `colorArgb` INTEGER, `isAllDay` INTEGER NOT NULL, `startDate` TEXT, `endDate` TEXT, `startInstant` INTEGER, `endInstant` INTEGER, `zoneId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`calendarId`) REFERENCES `calendars`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_calendarId` ON `events` (`calendarId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_startDate` ON `events` (`startDate`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_endDate` ON `events` (`endDate`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_startInstant` ON `events` (`startInstant`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_endInstant` ON `events` (`endInstant`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `event_recurrences` (`id` TEXT NOT NULL, `eventId` TEXT NOT NULL, `rrule` TEXT NOT NULL, `untilDate` TEXT, `occurrenceCount` INTEGER, `exceptionDates` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`eventId`) REFERENCES `events`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_event_recurrences_eventId` ON `event_recurrences` (`eventId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `reminders` (`id` TEXT NOT NULL, `eventId` TEXT, `taskId` TEXT, `offsetMinutes` INTEGER, `triggerAt` INTEGER, `isEnabled` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`eventId`) REFERENCES `events`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`taskId`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_eventId` ON `reminders` (`eventId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_taskId` ON `reminders` (`taskId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_triggerAt` ON `reminders` (`triggerAt`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `details` TEXT, `dueDate` TEXT, `priority` INTEGER NOT NULL, `isCompleted` INTEGER NOT NULL, `completedAt` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_dueDate` ON `tasks` (`dueDate`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_isCompleted` ON `tasks` (`isCompleted`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notes` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, `linkedDate` TEXT, `eventId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`eventId`) REFERENCES `events`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_eventId` ON `notes` (`eventId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_linkedDate` ON `notes` (`linkedDate`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `holidays` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `officialName` TEXT NOT NULL, `filipinoName` TEXT, `category` TEXT NOT NULL, `scope` TEXT NOT NULL, `verificationStatus` TEXT NOT NULL, `proclamationNumber` TEXT, `sourceId` TEXT, `lastVerifiedAt` INTEGER, `datasetVersion` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sourceId`) REFERENCES `holiday_sources`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holidays_date` ON `holidays` (`date`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holidays_scope` ON `holidays` (`scope`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holidays_sourceId` ON `holidays` (`sourceId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holidays_verificationStatus` ON `holidays` (`verificationStatus`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `holiday_areas` (`holidayId` TEXT NOT NULL, `areaId` TEXT NOT NULL, PRIMARY KEY(`holidayId`, `areaId`), FOREIGN KEY(`holidayId`) REFERENCES `holidays`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`areaId`) REFERENCES `geographic_areas`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holiday_areas_areaId` ON `holiday_areas` (`areaId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `geographic_areas` (`id` TEXT NOT NULL, `scope` TEXT NOT NULL, `name` TEXT NOT NULL, `filipinoName` TEXT, `parentId` TEXT, PRIMARY KEY(`id`), FOREIGN KEY(`parentId`) REFERENCES `geographic_areas`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_geographic_areas_parentId` ON `geographic_areas` (`parentId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_geographic_areas_scope` ON `geographic_areas` (`scope`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `holiday_sources` (`id` TEXT NOT NULL, `issuingAuthority` TEXT NOT NULL, `documentId` TEXT, `url` TEXT, `publishedDate` TEXT, `retrievedAt` INTEGER, `title` TEXT, `signedDate` TEXT, `sha256` TEXT, `retrievalMethod` TEXT, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `sync_state` (`feedId` TEXT NOT NULL, `datasetVersion` TEXT, `etag` TEXT, `lastModified` TEXT, `lastAttemptAt` INTEGER, `lastSuccessAt` INTEGER, `lastError` TEXT, `datasetSha256` TEXT, `datasetChannel` TEXT, `datasetInstalledAt` INTEGER, PRIMARY KEY(`feedId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `holiday_change_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `holidayId` TEXT NOT NULL, `changeType` TEXT NOT NULL, `previousJson` TEXT, `newJson` TEXT, `datasetVersion` TEXT NOT NULL, `changedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holiday_change_history_holidayId` ON `holiday_change_history` (`holidayId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_holiday_change_history_changedAt` ON `holiday_change_history` (`changedAt`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `user_preferences` (`name` TEXT NOT NULL, `value` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`name`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3c17d3cd0fd1ccd9e7a7dd7bcf7e3e1c')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `calendars`")
        connection.execSQL("DROP TABLE IF EXISTS `events`")
        connection.execSQL("DROP TABLE IF EXISTS `event_recurrences`")
        connection.execSQL("DROP TABLE IF EXISTS `reminders`")
        connection.execSQL("DROP TABLE IF EXISTS `tasks`")
        connection.execSQL("DROP TABLE IF EXISTS `notes`")
        connection.execSQL("DROP TABLE IF EXISTS `holidays`")
        connection.execSQL("DROP TABLE IF EXISTS `holiday_areas`")
        connection.execSQL("DROP TABLE IF EXISTS `geographic_areas`")
        connection.execSQL("DROP TABLE IF EXISTS `holiday_sources`")
        connection.execSQL("DROP TABLE IF EXISTS `sync_state`")
        connection.execSQL("DROP TABLE IF EXISTS `holiday_change_history`")
        connection.execSQL("DROP TABLE IF EXISTS `user_preferences`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsCalendars: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCalendars.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCalendars.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCalendars.put("colorArgb", TableInfo.Column("colorArgb", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCalendars.put("isDefault", TableInfo.Column("isDefault", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCalendars.put("isVisible", TableInfo.Column("isVisible", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCalendars.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCalendars.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCalendars: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCalendars: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCalendars: TableInfo = TableInfo("calendars", _columnsCalendars,
            _foreignKeysCalendars, _indicesCalendars)
        val _existingCalendars: TableInfo = read(connection, "calendars")
        if (!_infoCalendars.equals(_existingCalendars)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |calendars(com.patronhubdevs.calendar.data.local.entity.CalendarEntity).
              | Expected:
              |""".trimMargin() + _infoCalendars + """
              |
              | Found:
              |""".trimMargin() + _existingCalendars)
        }
        val _columnsEvents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsEvents.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("calendarId", TableInfo.Column("calendarId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("description", TableInfo.Column("description", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("location", TableInfo.Column("location", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("colorArgb", TableInfo.Column("colorArgb", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("isAllDay", TableInfo.Column("isAllDay", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("startDate", TableInfo.Column("startDate", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("endDate", TableInfo.Column("endDate", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("startInstant", TableInfo.Column("startInstant", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("endInstant", TableInfo.Column("endInstant", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("zoneId", TableInfo.Column("zoneId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEvents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysEvents.add(TableInfo.ForeignKey("calendars", "CASCADE", "NO ACTION",
            listOf("calendarId"), listOf("id")))
        val _indicesEvents: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesEvents.add(TableInfo.Index("index_events_calendarId", false, listOf("calendarId"),
            listOf("ASC")))
        _indicesEvents.add(TableInfo.Index("index_events_startDate", false, listOf("startDate"),
            listOf("ASC")))
        _indicesEvents.add(TableInfo.Index("index_events_endDate", false, listOf("endDate"),
            listOf("ASC")))
        _indicesEvents.add(TableInfo.Index("index_events_startInstant", false,
            listOf("startInstant"), listOf("ASC")))
        _indicesEvents.add(TableInfo.Index("index_events_endInstant", false, listOf("endInstant"),
            listOf("ASC")))
        val _infoEvents: TableInfo = TableInfo("events", _columnsEvents, _foreignKeysEvents,
            _indicesEvents)
        val _existingEvents: TableInfo = read(connection, "events")
        if (!_infoEvents.equals(_existingEvents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |events(com.patronhubdevs.calendar.data.local.entity.EventEntity).
              | Expected:
              |""".trimMargin() + _infoEvents + """
              |
              | Found:
              |""".trimMargin() + _existingEvents)
        }
        val _columnsEventRecurrences: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsEventRecurrences.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventRecurrences.put("eventId", TableInfo.Column("eventId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventRecurrences.put("rrule", TableInfo.Column("rrule", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventRecurrences.put("untilDate", TableInfo.Column("untilDate", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEventRecurrences.put("occurrenceCount", TableInfo.Column("occurrenceCount",
            "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEventRecurrences.put("exceptionDates", TableInfo.Column("exceptionDates", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEventRecurrences: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysEventRecurrences.add(TableInfo.ForeignKey("events", "CASCADE", "NO ACTION",
            listOf("eventId"), listOf("id")))
        val _indicesEventRecurrences: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesEventRecurrences.add(TableInfo.Index("index_event_recurrences_eventId", true,
            listOf("eventId"), listOf("ASC")))
        val _infoEventRecurrences: TableInfo = TableInfo("event_recurrences",
            _columnsEventRecurrences, _foreignKeysEventRecurrences, _indicesEventRecurrences)
        val _existingEventRecurrences: TableInfo = read(connection, "event_recurrences")
        if (!_infoEventRecurrences.equals(_existingEventRecurrences)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |event_recurrences(com.patronhubdevs.calendar.data.local.entity.EventRecurrenceEntity).
              | Expected:
              |""".trimMargin() + _infoEventRecurrences + """
              |
              | Found:
              |""".trimMargin() + _existingEventRecurrences)
        }
        val _columnsReminders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReminders.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("eventId", TableInfo.Column("eventId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("taskId", TableInfo.Column("taskId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("offsetMinutes", TableInfo.Column("offsetMinutes", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("triggerAt", TableInfo.Column("triggerAt", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("isEnabled", TableInfo.Column("isEnabled", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReminders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysReminders.add(TableInfo.ForeignKey("events", "CASCADE", "NO ACTION",
            listOf("eventId"), listOf("id")))
        _foreignKeysReminders.add(TableInfo.ForeignKey("tasks", "CASCADE", "NO ACTION",
            listOf("taskId"), listOf("id")))
        val _indicesReminders: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesReminders.add(TableInfo.Index("index_reminders_eventId", false, listOf("eventId"),
            listOf("ASC")))
        _indicesReminders.add(TableInfo.Index("index_reminders_taskId", false, listOf("taskId"),
            listOf("ASC")))
        _indicesReminders.add(TableInfo.Index("index_reminders_triggerAt", false,
            listOf("triggerAt"), listOf("ASC")))
        val _infoReminders: TableInfo = TableInfo("reminders", _columnsReminders,
            _foreignKeysReminders, _indicesReminders)
        val _existingReminders: TableInfo = read(connection, "reminders")
        if (!_infoReminders.equals(_existingReminders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |reminders(com.patronhubdevs.calendar.data.local.entity.ReminderEntity).
              | Expected:
              |""".trimMargin() + _infoReminders + """
              |
              | Found:
              |""".trimMargin() + _existingReminders)
        }
        val _columnsTasks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTasks.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("details", TableInfo.Column("details", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("dueDate", TableInfo.Column("dueDate", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("priority", TableInfo.Column("priority", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("isCompleted", TableInfo.Column("isCompleted", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("completedAt", TableInfo.Column("completedAt", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTasks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTasks: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTasks.add(TableInfo.Index("index_tasks_dueDate", false, listOf("dueDate"),
            listOf("ASC")))
        _indicesTasks.add(TableInfo.Index("index_tasks_isCompleted", false, listOf("isCompleted"),
            listOf("ASC")))
        val _infoTasks: TableInfo = TableInfo("tasks", _columnsTasks, _foreignKeysTasks,
            _indicesTasks)
        val _existingTasks: TableInfo = read(connection, "tasks")
        if (!_infoTasks.equals(_existingTasks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |tasks(com.patronhubdevs.calendar.data.local.entity.TaskEntity).
              | Expected:
              |""".trimMargin() + _infoTasks + """
              |
              | Found:
              |""".trimMargin() + _existingTasks)
        }
        val _columnsNotes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotes.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("body", TableInfo.Column("body", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("linkedDate", TableInfo.Column("linkedDate", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("eventId", TableInfo.Column("eventId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysNotes.add(TableInfo.ForeignKey("events", "SET NULL", "NO ACTION",
            listOf("eventId"), listOf("id")))
        val _indicesNotes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesNotes.add(TableInfo.Index("index_notes_eventId", false, listOf("eventId"),
            listOf("ASC")))
        _indicesNotes.add(TableInfo.Index("index_notes_linkedDate", false, listOf("linkedDate"),
            listOf("ASC")))
        val _infoNotes: TableInfo = TableInfo("notes", _columnsNotes, _foreignKeysNotes,
            _indicesNotes)
        val _existingNotes: TableInfo = read(connection, "notes")
        if (!_infoNotes.equals(_existingNotes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notes(com.patronhubdevs.calendar.data.local.entity.NoteEntity).
              | Expected:
              |""".trimMargin() + _infoNotes + """
              |
              | Found:
              |""".trimMargin() + _existingNotes)
        }
        val _columnsHolidays: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHolidays.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("date", TableInfo.Column("date", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("officialName", TableInfo.Column("officialName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("filipinoName", TableInfo.Column("filipinoName", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("scope", TableInfo.Column("scope", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("verificationStatus", TableInfo.Column("verificationStatus", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("proclamationNumber", TableInfo.Column("proclamationNumber", "TEXT",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("sourceId", TableInfo.Column("sourceId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("lastVerifiedAt", TableInfo.Column("lastVerifiedAt", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidays.put("datasetVersion", TableInfo.Column("datasetVersion", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHolidays: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysHolidays.add(TableInfo.ForeignKey("holiday_sources", "SET NULL", "NO ACTION",
            listOf("sourceId"), listOf("id")))
        val _indicesHolidays: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesHolidays.add(TableInfo.Index("index_holidays_date", false, listOf("date"),
            listOf("ASC")))
        _indicesHolidays.add(TableInfo.Index("index_holidays_scope", false, listOf("scope"),
            listOf("ASC")))
        _indicesHolidays.add(TableInfo.Index("index_holidays_sourceId", false, listOf("sourceId"),
            listOf("ASC")))
        _indicesHolidays.add(TableInfo.Index("index_holidays_verificationStatus", false,
            listOf("verificationStatus"), listOf("ASC")))
        val _infoHolidays: TableInfo = TableInfo("holidays", _columnsHolidays, _foreignKeysHolidays,
            _indicesHolidays)
        val _existingHolidays: TableInfo = read(connection, "holidays")
        if (!_infoHolidays.equals(_existingHolidays)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |holidays(com.patronhubdevs.calendar.data.local.entity.HolidayEntity).
              | Expected:
              |""".trimMargin() + _infoHolidays + """
              |
              | Found:
              |""".trimMargin() + _existingHolidays)
        }
        val _columnsHolidayAreas: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHolidayAreas.put("holidayId", TableInfo.Column("holidayId", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayAreas.put("areaId", TableInfo.Column("areaId", "TEXT", true, 2, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHolidayAreas: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysHolidayAreas.add(TableInfo.ForeignKey("holidays", "CASCADE", "NO ACTION",
            listOf("holidayId"), listOf("id")))
        _foreignKeysHolidayAreas.add(TableInfo.ForeignKey("geographic_areas", "CASCADE",
            "NO ACTION", listOf("areaId"), listOf("id")))
        val _indicesHolidayAreas: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesHolidayAreas.add(TableInfo.Index("index_holiday_areas_areaId", false,
            listOf("areaId"), listOf("ASC")))
        val _infoHolidayAreas: TableInfo = TableInfo("holiday_areas", _columnsHolidayAreas,
            _foreignKeysHolidayAreas, _indicesHolidayAreas)
        val _existingHolidayAreas: TableInfo = read(connection, "holiday_areas")
        if (!_infoHolidayAreas.equals(_existingHolidayAreas)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |holiday_areas(com.patronhubdevs.calendar.data.local.entity.HolidayAreaEntity).
              | Expected:
              |""".trimMargin() + _infoHolidayAreas + """
              |
              | Found:
              |""".trimMargin() + _existingHolidayAreas)
        }
        val _columnsGeographicAreas: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGeographicAreas.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGeographicAreas.put("scope", TableInfo.Column("scope", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGeographicAreas.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGeographicAreas.put("filipinoName", TableInfo.Column("filipinoName", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGeographicAreas.put("parentId", TableInfo.Column("parentId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGeographicAreas: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysGeographicAreas.add(TableInfo.ForeignKey("geographic_areas", "RESTRICT",
            "NO ACTION", listOf("parentId"), listOf("id")))
        val _indicesGeographicAreas: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesGeographicAreas.add(TableInfo.Index("index_geographic_areas_parentId", false,
            listOf("parentId"), listOf("ASC")))
        _indicesGeographicAreas.add(TableInfo.Index("index_geographic_areas_scope", false,
            listOf("scope"), listOf("ASC")))
        val _infoGeographicAreas: TableInfo = TableInfo("geographic_areas", _columnsGeographicAreas,
            _foreignKeysGeographicAreas, _indicesGeographicAreas)
        val _existingGeographicAreas: TableInfo = read(connection, "geographic_areas")
        if (!_infoGeographicAreas.equals(_existingGeographicAreas)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |geographic_areas(com.patronhubdevs.calendar.data.local.entity.GeographicAreaEntity).
              | Expected:
              |""".trimMargin() + _infoGeographicAreas + """
              |
              | Found:
              |""".trimMargin() + _existingGeographicAreas)
        }
        val _columnsHolidaySources: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHolidaySources.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("issuingAuthority", TableInfo.Column("issuingAuthority", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("documentId", TableInfo.Column("documentId", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("url", TableInfo.Column("url", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("publishedDate", TableInfo.Column("publishedDate", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("retrievedAt", TableInfo.Column("retrievedAt", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("title", TableInfo.Column("title", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("signedDate", TableInfo.Column("signedDate", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("sha256", TableInfo.Column("sha256", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidaySources.put("retrievalMethod", TableInfo.Column("retrievalMethod", "TEXT",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHolidaySources: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHolidaySources: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHolidaySources: TableInfo = TableInfo("holiday_sources", _columnsHolidaySources,
            _foreignKeysHolidaySources, _indicesHolidaySources)
        val _existingHolidaySources: TableInfo = read(connection, "holiday_sources")
        if (!_infoHolidaySources.equals(_existingHolidaySources)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |holiday_sources(com.patronhubdevs.calendar.data.local.entity.HolidaySourceEntity).
              | Expected:
              |""".trimMargin() + _infoHolidaySources + """
              |
              | Found:
              |""".trimMargin() + _existingHolidaySources)
        }
        val _columnsSyncState: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSyncState.put("feedId", TableInfo.Column("feedId", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("datasetVersion", TableInfo.Column("datasetVersion", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("etag", TableInfo.Column("etag", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("lastModified", TableInfo.Column("lastModified", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("lastAttemptAt", TableInfo.Column("lastAttemptAt", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("lastSuccessAt", TableInfo.Column("lastSuccessAt", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("lastError", TableInfo.Column("lastError", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("datasetSha256", TableInfo.Column("datasetSha256", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("datasetChannel", TableInfo.Column("datasetChannel", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSyncState.put("datasetInstalledAt", TableInfo.Column("datasetInstalledAt",
            "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSyncState: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSyncState: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSyncState: TableInfo = TableInfo("sync_state", _columnsSyncState,
            _foreignKeysSyncState, _indicesSyncState)
        val _existingSyncState: TableInfo = read(connection, "sync_state")
        if (!_infoSyncState.equals(_existingSyncState)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |sync_state(com.patronhubdevs.calendar.data.local.entity.SyncStateEntity).
              | Expected:
              |""".trimMargin() + _infoSyncState + """
              |
              | Found:
              |""".trimMargin() + _existingSyncState)
        }
        val _columnsHolidayChangeHistory: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHolidayChangeHistory.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayChangeHistory.put("holidayId", TableInfo.Column("holidayId", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayChangeHistory.put("changeType", TableInfo.Column("changeType", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayChangeHistory.put("previousJson", TableInfo.Column("previousJson", "TEXT",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayChangeHistory.put("newJson", TableInfo.Column("newJson", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayChangeHistory.put("datasetVersion", TableInfo.Column("datasetVersion",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHolidayChangeHistory.put("changedAt", TableInfo.Column("changedAt", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHolidayChangeHistory: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHolidayChangeHistory: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesHolidayChangeHistory.add(TableInfo.Index("index_holiday_change_history_holidayId",
            false, listOf("holidayId"), listOf("ASC")))
        _indicesHolidayChangeHistory.add(TableInfo.Index("index_holiday_change_history_changedAt",
            false, listOf("changedAt"), listOf("ASC")))
        val _infoHolidayChangeHistory: TableInfo = TableInfo("holiday_change_history",
            _columnsHolidayChangeHistory, _foreignKeysHolidayChangeHistory,
            _indicesHolidayChangeHistory)
        val _existingHolidayChangeHistory: TableInfo = read(connection, "holiday_change_history")
        if (!_infoHolidayChangeHistory.equals(_existingHolidayChangeHistory)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |holiday_change_history(com.patronhubdevs.calendar.data.local.entity.HolidayChangeHistoryEntity).
              | Expected:
              |""".trimMargin() + _infoHolidayChangeHistory + """
              |
              | Found:
              |""".trimMargin() + _existingHolidayChangeHistory)
        }
        val _columnsUserPreferences: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUserPreferences.put("name", TableInfo.Column("name", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserPreferences.put("value", TableInfo.Column("value", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUserPreferences.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUserPreferences: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUserPreferences: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUserPreferences: TableInfo = TableInfo("user_preferences", _columnsUserPreferences,
            _foreignKeysUserPreferences, _indicesUserPreferences)
        val _existingUserPreferences: TableInfo = read(connection, "user_preferences")
        if (!_infoUserPreferences.equals(_existingUserPreferences)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |user_preferences(com.patronhubdevs.calendar.data.local.entity.UserPreferenceEntity).
              | Expected:
              |""".trimMargin() + _infoUserPreferences + """
              |
              | Found:
              |""".trimMargin() + _existingUserPreferences)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "calendars", "events",
        "event_recurrences", "reminders", "tasks", "notes", "holidays", "holiday_areas",
        "geographic_areas", "holiday_sources", "sync_state", "holiday_change_history",
        "user_preferences")
  }

  public override fun clearAllTables() {
    super.performClear(true, "calendars", "events", "event_recurrences", "reminders", "tasks",
        "notes", "holidays", "holiday_areas", "geographic_areas", "holiday_sources", "sync_state",
        "holiday_change_history", "user_preferences")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(CalendarDao::class, CalendarDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(EventDao::class, EventDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(EventRecurrenceDao::class,
        EventRecurrenceDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ReminderDao::class, ReminderDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(TaskDao::class, TaskDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NoteDao::class, NoteDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(HolidayDao::class, HolidayDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SyncStateDao::class, SyncStateDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(UserPreferenceDao::class, UserPreferenceDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun calendarDao(): CalendarDao = _calendarDao.value

  public override fun eventDao(): EventDao = _eventDao.value

  public override fun eventRecurrenceDao(): EventRecurrenceDao = _eventRecurrenceDao.value

  public override fun reminderDao(): ReminderDao = _reminderDao.value

  public override fun taskDao(): TaskDao = _taskDao.value

  public override fun noteDao(): NoteDao = _noteDao.value

  public override fun holidayDao(): HolidayDao = _holidayDao.value

  public override fun syncStateDao(): SyncStateDao = _syncStateDao.value

  public override fun userPreferenceDao(): UserPreferenceDao = _userPreferenceDao.value
}
