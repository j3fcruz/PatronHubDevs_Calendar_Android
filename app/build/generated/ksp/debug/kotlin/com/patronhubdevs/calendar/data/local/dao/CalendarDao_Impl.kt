package com.patronhubdevs.calendar.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.patronhubdevs.calendar.`data`.local.Converters
import com.patronhubdevs.calendar.`data`.local.entity.CalendarEntity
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
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class CalendarDao_Impl(
  __db: RoomDatabase,
) : CalendarDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfCalendarEntity: EntityUpsertAdapter<CalendarEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfCalendarEntity = EntityUpsertAdapter<CalendarEntity>(object :
        EntityInsertAdapter<CalendarEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `calendars` (`id`,`name`,`colorArgb`,`isDefault`,`isVisible`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CalendarEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.colorArgb.toLong())
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        val _tmp_1: Int = if (entity.isVisible) 1 else 0
        statement.bindLong(5, _tmp_1.toLong())
        val _tmp_2: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_2 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_2)
        }
        val _tmp_3: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_3 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_3)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<CalendarEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `calendars` SET `id` = ?,`name` = ?,`colorArgb` = ?,`isDefault` = ?,`isVisible` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CalendarEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.colorArgb.toLong())
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        val _tmp_1: Int = if (entity.isVisible) 1 else 0
        statement.bindLong(5, _tmp_1.toLong())
        val _tmp_2: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_2 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_2)
        }
        val _tmp_3: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_3 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_3)
        }
        statement.bindText(8, entity.id)
      }
    })
  }

  public override suspend fun upsert(calendar: CalendarEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __upsertAdapterOfCalendarEntity.upsert(_connection, calendar)
  }

  public override fun observeAll(): Flow<List<CalendarEntity>> {
    val _sql: String = "SELECT * FROM calendars ORDER BY isDefault DESC, name COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("calendars")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _columnIndexOfIsVisible: Int = getColumnIndexOrThrow(_stmt, "isVisible")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<CalendarEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CalendarEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorArgb: Int
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb).toInt()
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          val _tmpIsVisible: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsVisible).toInt()
          _tmpIsVisible = _tmp_1 != 0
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
          val _tmpUpdatedAt: Instant
          val _tmp_4: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_5: Instant? = __converters.toInstant(_tmp_4)
          if (_tmp_5 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_5
          }
          _item =
              CalendarEntity(_tmpId,_tmpName,_tmpColorArgb,_tmpIsDefault,_tmpIsVisible,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getDefault(): CalendarEntity? {
    val _sql: String = "SELECT * FROM calendars WHERE isDefault = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _columnIndexOfIsVisible: Int = getColumnIndexOrThrow(_stmt, "isVisible")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: CalendarEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorArgb: Int
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb).toInt()
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          val _tmpIsVisible: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsVisible).toInt()
          _tmpIsVisible = _tmp_1 != 0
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
          val _tmpUpdatedAt: Instant
          val _tmp_4: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_5: Instant? = __converters.toInstant(_tmp_4)
          if (_tmp_5 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_5
          }
          _result =
              CalendarEntity(_tmpId,_tmpName,_tmpColorArgb,_tmpIsDefault,_tmpIsVisible,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
