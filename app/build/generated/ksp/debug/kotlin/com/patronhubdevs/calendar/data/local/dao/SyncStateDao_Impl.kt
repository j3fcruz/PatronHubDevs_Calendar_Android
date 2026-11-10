package com.patronhubdevs.calendar.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.patronhubdevs.calendar.`data`.local.Converters
import com.patronhubdevs.calendar.`data`.local.entity.SyncStateEntity
import java.time.Instant
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SyncStateDao_Impl(
  __db: RoomDatabase,
) : SyncStateDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfSyncStateEntity: EntityUpsertAdapter<SyncStateEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfSyncStateEntity = EntityUpsertAdapter<SyncStateEntity>(object :
        EntityInsertAdapter<SyncStateEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `sync_state` (`feedId`,`datasetVersion`,`etag`,`lastModified`,`lastAttemptAt`,`lastSuccessAt`,`lastError`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SyncStateEntity) {
        statement.bindText(1, entity.feedId)
        val _tmpDatasetVersion: String? = entity.datasetVersion
        if (_tmpDatasetVersion == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpDatasetVersion)
        }
        val _tmpEtag: String? = entity.etag
        if (_tmpEtag == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpEtag)
        }
        val _tmpLastModified: String? = entity.lastModified
        if (_tmpLastModified == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpLastModified)
        }
        val _tmpLastAttemptAt: Instant? = entity.lastAttemptAt
        val _tmp: Long? = __converters.fromInstant(_tmpLastAttemptAt)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmp)
        }
        val _tmpLastSuccessAt: Instant? = entity.lastSuccessAt
        val _tmp_1: Long? = __converters.fromInstant(_tmpLastSuccessAt)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_1)
        }
        val _tmpLastError: String? = entity.lastError
        if (_tmpLastError == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpLastError)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<SyncStateEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `sync_state` SET `feedId` = ?,`datasetVersion` = ?,`etag` = ?,`lastModified` = ?,`lastAttemptAt` = ?,`lastSuccessAt` = ?,`lastError` = ? WHERE `feedId` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SyncStateEntity) {
        statement.bindText(1, entity.feedId)
        val _tmpDatasetVersion: String? = entity.datasetVersion
        if (_tmpDatasetVersion == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpDatasetVersion)
        }
        val _tmpEtag: String? = entity.etag
        if (_tmpEtag == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpEtag)
        }
        val _tmpLastModified: String? = entity.lastModified
        if (_tmpLastModified == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpLastModified)
        }
        val _tmpLastAttemptAt: Instant? = entity.lastAttemptAt
        val _tmp: Long? = __converters.fromInstant(_tmpLastAttemptAt)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmp)
        }
        val _tmpLastSuccessAt: Instant? = entity.lastSuccessAt
        val _tmp_1: Long? = __converters.fromInstant(_tmpLastSuccessAt)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_1)
        }
        val _tmpLastError: String? = entity.lastError
        if (_tmpLastError == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpLastError)
        }
        statement.bindText(8, entity.feedId)
      }
    })
  }

  public override suspend fun upsert(state: SyncStateEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __upsertAdapterOfSyncStateEntity.upsert(_connection, state)
  }

  public override suspend fun `get`(feedId: String): SyncStateEntity? {
    val _sql: String = "SELECT * FROM sync_state WHERE feedId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, feedId)
        val _columnIndexOfFeedId: Int = getColumnIndexOrThrow(_stmt, "feedId")
        val _columnIndexOfDatasetVersion: Int = getColumnIndexOrThrow(_stmt, "datasetVersion")
        val _columnIndexOfEtag: Int = getColumnIndexOrThrow(_stmt, "etag")
        val _columnIndexOfLastModified: Int = getColumnIndexOrThrow(_stmt, "lastModified")
        val _columnIndexOfLastAttemptAt: Int = getColumnIndexOrThrow(_stmt, "lastAttemptAt")
        val _columnIndexOfLastSuccessAt: Int = getColumnIndexOrThrow(_stmt, "lastSuccessAt")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _result: SyncStateEntity?
        if (_stmt.step()) {
          val _tmpFeedId: String
          _tmpFeedId = _stmt.getText(_columnIndexOfFeedId)
          val _tmpDatasetVersion: String?
          if (_stmt.isNull(_columnIndexOfDatasetVersion)) {
            _tmpDatasetVersion = null
          } else {
            _tmpDatasetVersion = _stmt.getText(_columnIndexOfDatasetVersion)
          }
          val _tmpEtag: String?
          if (_stmt.isNull(_columnIndexOfEtag)) {
            _tmpEtag = null
          } else {
            _tmpEtag = _stmt.getText(_columnIndexOfEtag)
          }
          val _tmpLastModified: String?
          if (_stmt.isNull(_columnIndexOfLastModified)) {
            _tmpLastModified = null
          } else {
            _tmpLastModified = _stmt.getText(_columnIndexOfLastModified)
          }
          val _tmpLastAttemptAt: Instant?
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfLastAttemptAt)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfLastAttemptAt)
          }
          _tmpLastAttemptAt = __converters.toInstant(_tmp)
          val _tmpLastSuccessAt: Instant?
          val _tmp_1: Long?
          if (_stmt.isNull(_columnIndexOfLastSuccessAt)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getLong(_columnIndexOfLastSuccessAt)
          }
          _tmpLastSuccessAt = __converters.toInstant(_tmp_1)
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          _result =
              SyncStateEntity(_tmpFeedId,_tmpDatasetVersion,_tmpEtag,_tmpLastModified,_tmpLastAttemptAt,_tmpLastSuccessAt,_tmpLastError)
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
