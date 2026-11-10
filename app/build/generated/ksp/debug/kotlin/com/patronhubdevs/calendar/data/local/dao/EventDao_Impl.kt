package com.patronhubdevs.calendar.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.patronhubdevs.calendar.`data`.local.Converters
import com.patronhubdevs.calendar.`data`.local.entity.EventEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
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
public class EventDao_Impl(
  __db: RoomDatabase,
) : EventDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfEventEntity: EntityUpsertAdapter<EventEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfEventEntity = EntityUpsertAdapter<EventEntity>(object :
        EntityInsertAdapter<EventEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `events` (`id`,`calendarId`,`title`,`description`,`location`,`colorArgb`,`isAllDay`,`startDate`,`endDate`,`startInstant`,`endInstant`,`zoneId`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: EventEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.calendarId)
        statement.bindText(3, entity.title)
        val _tmpDescription: String? = entity.description
        if (_tmpDescription == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpDescription)
        }
        val _tmpLocation: String? = entity.location
        if (_tmpLocation == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpLocation)
        }
        val _tmpColorArgb: Int? = entity.colorArgb
        if (_tmpColorArgb == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpColorArgb.toLong())
        }
        val _tmp: Int = if (entity.isAllDay) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpStartDate: LocalDate? = entity.startDate
        val _tmp_1: String? = __converters.fromLocalDate(_tmpStartDate)
        if (_tmp_1 == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmp_1)
        }
        val _tmpEndDate: LocalDate? = entity.endDate
        val _tmp_2: String? = __converters.fromLocalDate(_tmpEndDate)
        if (_tmp_2 == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmp_2)
        }
        val _tmpStartInstant: Instant? = entity.startInstant
        val _tmp_3: Long? = __converters.fromInstant(_tmpStartInstant)
        if (_tmp_3 == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmp_3)
        }
        val _tmpEndInstant: Instant? = entity.endInstant
        val _tmp_4: Long? = __converters.fromInstant(_tmpEndInstant)
        if (_tmp_4 == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmp_4)
        }
        val _tmpZoneId: ZoneId? = entity.zoneId
        val _tmp_5: String? = __converters.fromZoneId(_tmpZoneId)
        if (_tmp_5 == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmp_5)
        }
        val _tmp_6: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_6 == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmp_6)
        }
        val _tmp_7: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_7 == null) {
          statement.bindNull(14)
        } else {
          statement.bindLong(14, _tmp_7)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<EventEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `events` SET `id` = ?,`calendarId` = ?,`title` = ?,`description` = ?,`location` = ?,`colorArgb` = ?,`isAllDay` = ?,`startDate` = ?,`endDate` = ?,`startInstant` = ?,`endInstant` = ?,`zoneId` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: EventEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.calendarId)
        statement.bindText(3, entity.title)
        val _tmpDescription: String? = entity.description
        if (_tmpDescription == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpDescription)
        }
        val _tmpLocation: String? = entity.location
        if (_tmpLocation == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpLocation)
        }
        val _tmpColorArgb: Int? = entity.colorArgb
        if (_tmpColorArgb == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpColorArgb.toLong())
        }
        val _tmp: Int = if (entity.isAllDay) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpStartDate: LocalDate? = entity.startDate
        val _tmp_1: String? = __converters.fromLocalDate(_tmpStartDate)
        if (_tmp_1 == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmp_1)
        }
        val _tmpEndDate: LocalDate? = entity.endDate
        val _tmp_2: String? = __converters.fromLocalDate(_tmpEndDate)
        if (_tmp_2 == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmp_2)
        }
        val _tmpStartInstant: Instant? = entity.startInstant
        val _tmp_3: Long? = __converters.fromInstant(_tmpStartInstant)
        if (_tmp_3 == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmp_3)
        }
        val _tmpEndInstant: Instant? = entity.endInstant
        val _tmp_4: Long? = __converters.fromInstant(_tmpEndInstant)
        if (_tmp_4 == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmp_4)
        }
        val _tmpZoneId: ZoneId? = entity.zoneId
        val _tmp_5: String? = __converters.fromZoneId(_tmpZoneId)
        if (_tmp_5 == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmp_5)
        }
        val _tmp_6: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_6 == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmp_6)
        }
        val _tmp_7: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_7 == null) {
          statement.bindNull(14)
        } else {
          statement.bindLong(14, _tmp_7)
        }
        statement.bindText(15, entity.id)
      }
    })
  }

  public override suspend fun upsert(event: EventEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __upsertAdapterOfEventEntity.upsert(_connection, event)
  }

  public override fun observeOverlapping(
    firstDate: LocalDate,
    lastDate: LocalDate,
    windowStart: Instant,
    windowEnd: Instant,
  ): Flow<List<EventEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM events
        |        WHERE (isAllDay = 1 AND startDate <= ? AND endDate >= ?)
        |           OR (isAllDay = 0 AND startInstant < ? AND endInstant >= ?)
        |        ORDER BY isAllDay DESC, startInstant ASC, title COLLATE NOCASE ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("events")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String? = __converters.fromLocalDate(lastDate)
        if (_tmp == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, _tmp)
        }
        _argIndex = 2
        val _tmp_1: String? = __converters.fromLocalDate(firstDate)
        if (_tmp_1 == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, _tmp_1)
        }
        _argIndex = 3
        val _tmp_2: Long? = __converters.fromInstant(windowEnd)
        if (_tmp_2 == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, _tmp_2)
        }
        _argIndex = 4
        val _tmp_3: Long? = __converters.fromInstant(windowStart)
        if (_tmp_3 == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, _tmp_3)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCalendarId: Int = getColumnIndexOrThrow(_stmt, "calendarId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLocation: Int = getColumnIndexOrThrow(_stmt, "location")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIsAllDay: Int = getColumnIndexOrThrow(_stmt, "isAllDay")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfEndDate: Int = getColumnIndexOrThrow(_stmt, "endDate")
        val _columnIndexOfStartInstant: Int = getColumnIndexOrThrow(_stmt, "startInstant")
        val _columnIndexOfEndInstant: Int = getColumnIndexOrThrow(_stmt, "endInstant")
        val _columnIndexOfZoneId: Int = getColumnIndexOrThrow(_stmt, "zoneId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<EventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: EventEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpCalendarId: String
          _tmpCalendarId = _stmt.getText(_columnIndexOfCalendarId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpLocation: String?
          if (_stmt.isNull(_columnIndexOfLocation)) {
            _tmpLocation = null
          } else {
            _tmpLocation = _stmt.getText(_columnIndexOfLocation)
          }
          val _tmpColorArgb: Int?
          if (_stmt.isNull(_columnIndexOfColorArgb)) {
            _tmpColorArgb = null
          } else {
            _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb).toInt()
          }
          val _tmpIsAllDay: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfIsAllDay).toInt()
          _tmpIsAllDay = _tmp_4 != 0
          val _tmpStartDate: LocalDate?
          val _tmp_5: String?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmp_5 = null
          } else {
            _tmp_5 = _stmt.getText(_columnIndexOfStartDate)
          }
          _tmpStartDate = __converters.toLocalDate(_tmp_5)
          val _tmpEndDate: LocalDate?
          val _tmp_6: String?
          if (_stmt.isNull(_columnIndexOfEndDate)) {
            _tmp_6 = null
          } else {
            _tmp_6 = _stmt.getText(_columnIndexOfEndDate)
          }
          _tmpEndDate = __converters.toLocalDate(_tmp_6)
          val _tmpStartInstant: Instant?
          val _tmp_7: Long?
          if (_stmt.isNull(_columnIndexOfStartInstant)) {
            _tmp_7 = null
          } else {
            _tmp_7 = _stmt.getLong(_columnIndexOfStartInstant)
          }
          _tmpStartInstant = __converters.toInstant(_tmp_7)
          val _tmpEndInstant: Instant?
          val _tmp_8: Long?
          if (_stmt.isNull(_columnIndexOfEndInstant)) {
            _tmp_8 = null
          } else {
            _tmp_8 = _stmt.getLong(_columnIndexOfEndInstant)
          }
          _tmpEndInstant = __converters.toInstant(_tmp_8)
          val _tmpZoneId: ZoneId?
          val _tmp_9: String?
          if (_stmt.isNull(_columnIndexOfZoneId)) {
            _tmp_9 = null
          } else {
            _tmp_9 = _stmt.getText(_columnIndexOfZoneId)
          }
          _tmpZoneId = __converters.toZoneId(_tmp_9)
          val _tmpCreatedAt: Instant
          val _tmp_10: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_10 = null
          } else {
            _tmp_10 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_11: Instant? = __converters.toInstant(_tmp_10)
          if (_tmp_11 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_11
          }
          val _tmpUpdatedAt: Instant
          val _tmp_12: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_12 = null
          } else {
            _tmp_12 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_13: Instant? = __converters.toInstant(_tmp_12)
          if (_tmp_13 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_13
          }
          _item =
              EventEntity(_tmpId,_tmpCalendarId,_tmpTitle,_tmpDescription,_tmpLocation,_tmpColorArgb,_tmpIsAllDay,_tmpStartDate,_tmpEndDate,_tmpStartInstant,_tmpEndInstant,_tmpZoneId,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: String): EventEntity? {
    val _sql: String = "SELECT * FROM events WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCalendarId: Int = getColumnIndexOrThrow(_stmt, "calendarId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLocation: Int = getColumnIndexOrThrow(_stmt, "location")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIsAllDay: Int = getColumnIndexOrThrow(_stmt, "isAllDay")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfEndDate: Int = getColumnIndexOrThrow(_stmt, "endDate")
        val _columnIndexOfStartInstant: Int = getColumnIndexOrThrow(_stmt, "startInstant")
        val _columnIndexOfEndInstant: Int = getColumnIndexOrThrow(_stmt, "endInstant")
        val _columnIndexOfZoneId: Int = getColumnIndexOrThrow(_stmt, "zoneId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: EventEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpCalendarId: String
          _tmpCalendarId = _stmt.getText(_columnIndexOfCalendarId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpLocation: String?
          if (_stmt.isNull(_columnIndexOfLocation)) {
            _tmpLocation = null
          } else {
            _tmpLocation = _stmt.getText(_columnIndexOfLocation)
          }
          val _tmpColorArgb: Int?
          if (_stmt.isNull(_columnIndexOfColorArgb)) {
            _tmpColorArgb = null
          } else {
            _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb).toInt()
          }
          val _tmpIsAllDay: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAllDay).toInt()
          _tmpIsAllDay = _tmp != 0
          val _tmpStartDate: LocalDate?
          val _tmp_1: String?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfStartDate)
          }
          _tmpStartDate = __converters.toLocalDate(_tmp_1)
          val _tmpEndDate: LocalDate?
          val _tmp_2: String?
          if (_stmt.isNull(_columnIndexOfEndDate)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfEndDate)
          }
          _tmpEndDate = __converters.toLocalDate(_tmp_2)
          val _tmpStartInstant: Instant?
          val _tmp_3: Long?
          if (_stmt.isNull(_columnIndexOfStartInstant)) {
            _tmp_3 = null
          } else {
            _tmp_3 = _stmt.getLong(_columnIndexOfStartInstant)
          }
          _tmpStartInstant = __converters.toInstant(_tmp_3)
          val _tmpEndInstant: Instant?
          val _tmp_4: Long?
          if (_stmt.isNull(_columnIndexOfEndInstant)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getLong(_columnIndexOfEndInstant)
          }
          _tmpEndInstant = __converters.toInstant(_tmp_4)
          val _tmpZoneId: ZoneId?
          val _tmp_5: String?
          if (_stmt.isNull(_columnIndexOfZoneId)) {
            _tmp_5 = null
          } else {
            _tmp_5 = _stmt.getText(_columnIndexOfZoneId)
          }
          _tmpZoneId = __converters.toZoneId(_tmp_5)
          val _tmpCreatedAt: Instant
          val _tmp_6: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_6 = null
          } else {
            _tmp_6 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_7: Instant? = __converters.toInstant(_tmp_6)
          if (_tmp_7 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_7
          }
          val _tmpUpdatedAt: Instant
          val _tmp_8: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_8 = null
          } else {
            _tmp_8 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_9: Instant? = __converters.toInstant(_tmp_8)
          if (_tmp_9 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_9
          }
          _result =
              EventEntity(_tmpId,_tmpCalendarId,_tmpTitle,_tmpDescription,_tmpLocation,_tmpColorArgb,_tmpIsAllDay,_tmpStartDate,_tmpEndDate,_tmpStartInstant,_tmpEndInstant,_tmpZoneId,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeById(id: String): Flow<EventEntity?> {
    val _sql: String = "SELECT * FROM events WHERE id = ?"
    return createFlow(__db, false, arrayOf("events")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCalendarId: Int = getColumnIndexOrThrow(_stmt, "calendarId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLocation: Int = getColumnIndexOrThrow(_stmt, "location")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIsAllDay: Int = getColumnIndexOrThrow(_stmt, "isAllDay")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfEndDate: Int = getColumnIndexOrThrow(_stmt, "endDate")
        val _columnIndexOfStartInstant: Int = getColumnIndexOrThrow(_stmt, "startInstant")
        val _columnIndexOfEndInstant: Int = getColumnIndexOrThrow(_stmt, "endInstant")
        val _columnIndexOfZoneId: Int = getColumnIndexOrThrow(_stmt, "zoneId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: EventEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpCalendarId: String
          _tmpCalendarId = _stmt.getText(_columnIndexOfCalendarId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpLocation: String?
          if (_stmt.isNull(_columnIndexOfLocation)) {
            _tmpLocation = null
          } else {
            _tmpLocation = _stmt.getText(_columnIndexOfLocation)
          }
          val _tmpColorArgb: Int?
          if (_stmt.isNull(_columnIndexOfColorArgb)) {
            _tmpColorArgb = null
          } else {
            _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb).toInt()
          }
          val _tmpIsAllDay: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAllDay).toInt()
          _tmpIsAllDay = _tmp != 0
          val _tmpStartDate: LocalDate?
          val _tmp_1: String?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfStartDate)
          }
          _tmpStartDate = __converters.toLocalDate(_tmp_1)
          val _tmpEndDate: LocalDate?
          val _tmp_2: String?
          if (_stmt.isNull(_columnIndexOfEndDate)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfEndDate)
          }
          _tmpEndDate = __converters.toLocalDate(_tmp_2)
          val _tmpStartInstant: Instant?
          val _tmp_3: Long?
          if (_stmt.isNull(_columnIndexOfStartInstant)) {
            _tmp_3 = null
          } else {
            _tmp_3 = _stmt.getLong(_columnIndexOfStartInstant)
          }
          _tmpStartInstant = __converters.toInstant(_tmp_3)
          val _tmpEndInstant: Instant?
          val _tmp_4: Long?
          if (_stmt.isNull(_columnIndexOfEndInstant)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getLong(_columnIndexOfEndInstant)
          }
          _tmpEndInstant = __converters.toInstant(_tmp_4)
          val _tmpZoneId: ZoneId?
          val _tmp_5: String?
          if (_stmt.isNull(_columnIndexOfZoneId)) {
            _tmp_5 = null
          } else {
            _tmp_5 = _stmt.getText(_columnIndexOfZoneId)
          }
          _tmpZoneId = __converters.toZoneId(_tmp_5)
          val _tmpCreatedAt: Instant
          val _tmp_6: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_6 = null
          } else {
            _tmp_6 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_7: Instant? = __converters.toInstant(_tmp_6)
          if (_tmp_7 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_7
          }
          val _tmpUpdatedAt: Instant
          val _tmp_8: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_8 = null
          } else {
            _tmp_8 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_9: Instant? = __converters.toInstant(_tmp_8)
          if (_tmp_9 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_9
          }
          _result =
              EventEntity(_tmpId,_tmpCalendarId,_tmpTitle,_tmpDescription,_tmpLocation,_tmpColorArgb,_tmpIsAllDay,_tmpStartDate,_tmpEndDate,_tmpStartInstant,_tmpEndInstant,_tmpZoneId,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String): Int {
    val _sql: String = "DELETE FROM events WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
