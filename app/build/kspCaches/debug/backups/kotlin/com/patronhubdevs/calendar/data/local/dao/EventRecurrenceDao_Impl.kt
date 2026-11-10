package com.patronhubdevs.calendar.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.patronhubdevs.calendar.`data`.local.Converters
import com.patronhubdevs.calendar.`data`.local.entity.EventRecurrenceEntity
import java.time.LocalDate
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class EventRecurrenceDao_Impl(
  __db: RoomDatabase,
) : EventRecurrenceDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfEventRecurrenceEntity: EntityUpsertAdapter<EventRecurrenceEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfEventRecurrenceEntity = EntityUpsertAdapter<EventRecurrenceEntity>(object
        : EntityInsertAdapter<EventRecurrenceEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `event_recurrences` (`id`,`eventId`,`rrule`,`untilDate`,`occurrenceCount`,`exceptionDates`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: EventRecurrenceEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.eventId)
        statement.bindText(3, entity.rrule)
        val _tmpUntilDate: LocalDate? = entity.untilDate
        val _tmp: String? = __converters.fromLocalDate(_tmpUntilDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        val _tmpOccurrenceCount: Int? = entity.occurrenceCount
        if (_tmpOccurrenceCount == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpOccurrenceCount.toLong())
        }
        val _tmp_1: String? = __converters.fromLocalDateList(entity.exceptionDates)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmp_1)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<EventRecurrenceEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `event_recurrences` SET `id` = ?,`eventId` = ?,`rrule` = ?,`untilDate` = ?,`occurrenceCount` = ?,`exceptionDates` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: EventRecurrenceEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.eventId)
        statement.bindText(3, entity.rrule)
        val _tmpUntilDate: LocalDate? = entity.untilDate
        val _tmp: String? = __converters.fromLocalDate(_tmpUntilDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        val _tmpOccurrenceCount: Int? = entity.occurrenceCount
        if (_tmpOccurrenceCount == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpOccurrenceCount.toLong())
        }
        val _tmp_1: String? = __converters.fromLocalDateList(entity.exceptionDates)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmp_1)
        }
        statement.bindText(7, entity.id)
      }
    })
  }

  public override suspend fun upsert(recurrence: EventRecurrenceEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfEventRecurrenceEntity.upsert(_connection, recurrence)
  }

  public override suspend fun getForEvent(eventId: String): EventRecurrenceEntity? {
    val _sql: String = "SELECT * FROM event_recurrences WHERE eventId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, eventId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEventId: Int = getColumnIndexOrThrow(_stmt, "eventId")
        val _columnIndexOfRrule: Int = getColumnIndexOrThrow(_stmt, "rrule")
        val _columnIndexOfUntilDate: Int = getColumnIndexOrThrow(_stmt, "untilDate")
        val _columnIndexOfOccurrenceCount: Int = getColumnIndexOrThrow(_stmt, "occurrenceCount")
        val _columnIndexOfExceptionDates: Int = getColumnIndexOrThrow(_stmt, "exceptionDates")
        val _result: EventRecurrenceEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpEventId: String
          _tmpEventId = _stmt.getText(_columnIndexOfEventId)
          val _tmpRrule: String
          _tmpRrule = _stmt.getText(_columnIndexOfRrule)
          val _tmpUntilDate: LocalDate?
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfUntilDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfUntilDate)
          }
          _tmpUntilDate = __converters.toLocalDate(_tmp)
          val _tmpOccurrenceCount: Int?
          if (_stmt.isNull(_columnIndexOfOccurrenceCount)) {
            _tmpOccurrenceCount = null
          } else {
            _tmpOccurrenceCount = _stmt.getLong(_columnIndexOfOccurrenceCount).toInt()
          }
          val _tmpExceptionDates: List<LocalDate>
          val _tmp_1: String?
          if (_stmt.isNull(_columnIndexOfExceptionDates)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfExceptionDates)
          }
          val _tmp_2: List<LocalDate>? = __converters.toLocalDateList(_tmp_1)
          if (_tmp_2 == null) {
            error("Expected NON-NULL 'kotlin.collections.List<java.time.LocalDate>', but it was NULL.")
          } else {
            _tmpExceptionDates = _tmp_2
          }
          _result =
              EventRecurrenceEntity(_tmpId,_tmpEventId,_tmpRrule,_tmpUntilDate,_tmpOccurrenceCount,_tmpExceptionDates)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteForEvent(eventId: String) {
    val _sql: String = "DELETE FROM event_recurrences WHERE eventId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, eventId)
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
