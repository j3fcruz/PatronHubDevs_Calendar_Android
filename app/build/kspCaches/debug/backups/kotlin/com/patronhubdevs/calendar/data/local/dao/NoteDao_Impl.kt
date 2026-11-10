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
import com.patronhubdevs.calendar.`data`.local.entity.NoteEntity
import java.time.Instant
import java.time.LocalDate
import javax.`annotation`.processing.Generated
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
public class NoteDao_Impl(
  __db: RoomDatabase,
) : NoteDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfNoteEntity: EntityUpsertAdapter<NoteEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfNoteEntity = EntityUpsertAdapter<NoteEntity>(object :
        EntityInsertAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `notes` (`id`,`title`,`body`,`linkedDate`,`eventId`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.body)
        val _tmpLinkedDate: LocalDate? = entity.linkedDate
        val _tmp: String? = __converters.fromLocalDate(_tmpLinkedDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        val _tmpEventId: String? = entity.eventId
        if (_tmpEventId == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpEventId)
        }
        val _tmp_1: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_1)
        }
        val _tmp_2: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_2 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_2)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `notes` SET `id` = ?,`title` = ?,`body` = ?,`linkedDate` = ?,`eventId` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.body)
        val _tmpLinkedDate: LocalDate? = entity.linkedDate
        val _tmp: String? = __converters.fromLocalDate(_tmpLinkedDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        val _tmpEventId: String? = entity.eventId
        if (_tmpEventId == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpEventId)
        }
        val _tmp_1: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_1)
        }
        val _tmp_2: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_2 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_2)
        }
        statement.bindText(8, entity.id)
      }
    })
  }

  public override suspend fun upsert(note: NoteEntity): Unit = performSuspending(__db, false, true)
      { _connection ->
    __upsertAdapterOfNoteEntity.upsert(_connection, note)
  }

  public override fun observeAll(): Flow<List<NoteEntity>> {
    val _sql: String = "SELECT * FROM notes ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBody: Int = getColumnIndexOrThrow(_stmt, "body")
        val _columnIndexOfLinkedDate: Int = getColumnIndexOrThrow(_stmt, "linkedDate")
        val _columnIndexOfEventId: Int = getColumnIndexOrThrow(_stmt, "eventId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBody: String
          _tmpBody = _stmt.getText(_columnIndexOfBody)
          val _tmpLinkedDate: LocalDate?
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfLinkedDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfLinkedDate)
          }
          _tmpLinkedDate = __converters.toLocalDate(_tmp)
          val _tmpEventId: String?
          if (_stmt.isNull(_columnIndexOfEventId)) {
            _tmpEventId = null
          } else {
            _tmpEventId = _stmt.getText(_columnIndexOfEventId)
          }
          val _tmpCreatedAt: Instant
          val _tmp_1: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_2: Instant? = __converters.toInstant(_tmp_1)
          if (_tmp_2 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_2
          }
          val _tmpUpdatedAt: Instant
          val _tmp_3: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_3 = null
          } else {
            _tmp_3 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_4: Instant? = __converters.toInstant(_tmp_3)
          if (_tmp_4 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_4
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpBody,_tmpLinkedDate,_tmpEventId,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun search(query: String): Flow<List<NoteEntity>> {
    val _sql: String =
        "SELECT * FROM notes WHERE title LIKE '%' || ? || '%' OR body LIKE '%' || ? || '%' ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        _argIndex = 2
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBody: Int = getColumnIndexOrThrow(_stmt, "body")
        val _columnIndexOfLinkedDate: Int = getColumnIndexOrThrow(_stmt, "linkedDate")
        val _columnIndexOfEventId: Int = getColumnIndexOrThrow(_stmt, "eventId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBody: String
          _tmpBody = _stmt.getText(_columnIndexOfBody)
          val _tmpLinkedDate: LocalDate?
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfLinkedDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfLinkedDate)
          }
          _tmpLinkedDate = __converters.toLocalDate(_tmp)
          val _tmpEventId: String?
          if (_stmt.isNull(_columnIndexOfEventId)) {
            _tmpEventId = null
          } else {
            _tmpEventId = _stmt.getText(_columnIndexOfEventId)
          }
          val _tmpCreatedAt: Instant
          val _tmp_1: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_2: Instant? = __converters.toInstant(_tmp_1)
          if (_tmp_2 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_2
          }
          val _tmpUpdatedAt: Instant
          val _tmp_3: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_3 = null
          } else {
            _tmp_3 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_4: Instant? = __converters.toInstant(_tmp_3)
          if (_tmp_4 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_4
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpBody,_tmpLinkedDate,_tmpEventId,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String) {
    val _sql: String = "DELETE FROM notes WHERE id = ?"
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
