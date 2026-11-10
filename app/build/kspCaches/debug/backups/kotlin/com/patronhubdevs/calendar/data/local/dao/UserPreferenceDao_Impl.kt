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
import com.patronhubdevs.calendar.`data`.local.entity.UserPreferenceEntity
import java.time.Instant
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
public class UserPreferenceDao_Impl(
  __db: RoomDatabase,
) : UserPreferenceDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfUserPreferenceEntity: EntityUpsertAdapter<UserPreferenceEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfUserPreferenceEntity = EntityUpsertAdapter<UserPreferenceEntity>(object :
        EntityInsertAdapter<UserPreferenceEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `user_preferences` (`name`,`value`,`updatedAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UserPreferenceEntity) {
        statement.bindText(1, entity.name)
        statement.bindText(2, entity.value)
        val _tmp: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmp)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<UserPreferenceEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `user_preferences` SET `name` = ?,`value` = ?,`updatedAt` = ? WHERE `name` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: UserPreferenceEntity) {
        statement.bindText(1, entity.name)
        statement.bindText(2, entity.value)
        val _tmp: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmp)
        }
        statement.bindText(4, entity.name)
      }
    })
  }

  public override suspend fun upsert(preference: UserPreferenceEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfUserPreferenceEntity.upsert(_connection, preference)
  }

  public override suspend fun `get`(name: String): UserPreferenceEntity? {
    val _sql: String = "SELECT * FROM user_preferences WHERE name = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: UserPreferenceEntity?
        if (_stmt.step()) {
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpValue: String
          _tmpValue = _stmt.getText(_columnIndexOfValue)
          val _tmpUpdatedAt: Instant
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_1: Instant? = __converters.toInstant(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_1
          }
          _result = UserPreferenceEntity(_tmpName,_tmpValue,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAll(): Flow<List<UserPreferenceEntity>> {
    val _sql: String = "SELECT * FROM user_preferences"
    return createFlow(__db, false, arrayOf("user_preferences")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<UserPreferenceEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UserPreferenceEntity
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpValue: String
          _tmpValue = _stmt.getText(_columnIndexOfValue)
          val _tmpUpdatedAt: Instant
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_1: Instant? = __converters.toInstant(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_1
          }
          _item = UserPreferenceEntity(_tmpName,_tmpValue,_tmpUpdatedAt)
          _result.add(_item)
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
