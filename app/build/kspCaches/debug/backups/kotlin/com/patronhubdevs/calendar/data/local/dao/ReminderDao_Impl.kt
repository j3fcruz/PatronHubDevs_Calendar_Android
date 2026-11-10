package com.patronhubdevs.calendar.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.patronhubdevs.calendar.`data`.local.Converters
import com.patronhubdevs.calendar.`data`.local.entity.ReminderEntity
import java.time.Instant
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ReminderDao_Impl(
  __db: RoomDatabase,
) : ReminderDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfReminderEntity: EntityUpsertAdapter<ReminderEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfReminderEntity = EntityUpsertAdapter<ReminderEntity>(object :
        EntityInsertAdapter<ReminderEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `reminders` (`id`,`eventId`,`taskId`,`offsetMinutes`,`triggerAt`,`isEnabled`,`createdAt`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ReminderEntity) {
        statement.bindText(1, entity.id)
        val _tmpEventId: String? = entity.eventId
        if (_tmpEventId == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpEventId)
        }
        val _tmpTaskId: String? = entity.taskId
        if (_tmpTaskId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpTaskId)
        }
        val _tmpOffsetMinutes: Int? = entity.offsetMinutes
        if (_tmpOffsetMinutes == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpOffsetMinutes.toLong())
        }
        val _tmpTriggerAt: Instant? = entity.triggerAt
        val _tmp: Long? = __converters.fromInstant(_tmpTriggerAt)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmp)
        }
        val _tmp_1: Int = if (entity.isEnabled) 1 else 0
        statement.bindLong(6, _tmp_1.toLong())
        val _tmp_2: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_2 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_2)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<ReminderEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `reminders` SET `id` = ?,`eventId` = ?,`taskId` = ?,`offsetMinutes` = ?,`triggerAt` = ?,`isEnabled` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ReminderEntity) {
        statement.bindText(1, entity.id)
        val _tmpEventId: String? = entity.eventId
        if (_tmpEventId == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpEventId)
        }
        val _tmpTaskId: String? = entity.taskId
        if (_tmpTaskId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpTaskId)
        }
        val _tmpOffsetMinutes: Int? = entity.offsetMinutes
        if (_tmpOffsetMinutes == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpOffsetMinutes.toLong())
        }
        val _tmpTriggerAt: Instant? = entity.triggerAt
        val _tmp: Long? = __converters.fromInstant(_tmpTriggerAt)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmp)
        }
        val _tmp_1: Int = if (entity.isEnabled) 1 else 0
        statement.bindLong(6, _tmp_1.toLong())
        val _tmp_2: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_2 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_2)
        }
        statement.bindText(8, entity.id)
      }
    })
  }

  public override suspend fun upsert(reminder: ReminderEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __upsertAdapterOfReminderEntity.upsert(_connection, reminder)
  }

  public override suspend fun getForEvent(eventId: String): List<ReminderEntity> {
    val _sql: String = "SELECT * FROM reminders WHERE eventId = ? ORDER BY offsetMinutes"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, eventId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEventId: Int = getColumnIndexOrThrow(_stmt, "eventId")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "taskId")
        val _columnIndexOfOffsetMinutes: Int = getColumnIndexOrThrow(_stmt, "offsetMinutes")
        val _columnIndexOfTriggerAt: Int = getColumnIndexOrThrow(_stmt, "triggerAt")
        val _columnIndexOfIsEnabled: Int = getColumnIndexOrThrow(_stmt, "isEnabled")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<ReminderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ReminderEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpEventId: String?
          if (_stmt.isNull(_columnIndexOfEventId)) {
            _tmpEventId = null
          } else {
            _tmpEventId = _stmt.getText(_columnIndexOfEventId)
          }
          val _tmpTaskId: String?
          if (_stmt.isNull(_columnIndexOfTaskId)) {
            _tmpTaskId = null
          } else {
            _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          }
          val _tmpOffsetMinutes: Int?
          if (_stmt.isNull(_columnIndexOfOffsetMinutes)) {
            _tmpOffsetMinutes = null
          } else {
            _tmpOffsetMinutes = _stmt.getLong(_columnIndexOfOffsetMinutes).toInt()
          }
          val _tmpTriggerAt: Instant?
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfTriggerAt)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfTriggerAt)
          }
          _tmpTriggerAt = __converters.toInstant(_tmp)
          val _tmpIsEnabled: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsEnabled).toInt()
          _tmpIsEnabled = _tmp_1 != 0
          val _tmpCreatedAt: Instant
          val _tmp_2: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_3: Instant? = __converters.toInstant(_tmp_2)
          if (_tmp_3 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_3
          }
          _item =
              ReminderEntity(_tmpId,_tmpEventId,_tmpTaskId,_tmpOffsetMinutes,_tmpTriggerAt,_tmpIsEnabled,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String) {
    val _sql: String = "DELETE FROM reminders WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
