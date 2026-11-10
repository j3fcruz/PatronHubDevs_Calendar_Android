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
import com.patronhubdevs.calendar.`data`.local.entity.TaskEntity
import java.time.Instant
import java.time.LocalDate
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
public class TaskDao_Impl(
  __db: RoomDatabase,
) : TaskDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfTaskEntity: EntityUpsertAdapter<TaskEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__upsertAdapterOfTaskEntity = EntityUpsertAdapter<TaskEntity>(object :
        EntityInsertAdapter<TaskEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `tasks` (`id`,`title`,`details`,`dueDate`,`priority`,`isCompleted`,`completedAt`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmpDetails: String? = entity.details
        if (_tmpDetails == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpDetails)
        }
        val _tmpDueDate: LocalDate? = entity.dueDate
        val _tmp: String? = __converters.fromLocalDate(_tmpDueDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        statement.bindLong(5, entity.priority.toLong())
        val _tmp_1: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(6, _tmp_1.toLong())
        val _tmpCompletedAt: Instant? = entity.completedAt
        val _tmp_2: Long? = __converters.fromInstant(_tmpCompletedAt)
        if (_tmp_2 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_2)
        }
        val _tmp_3: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_3 == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmp_3)
        }
        val _tmp_4: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_4 == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmp_4)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<TaskEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `tasks` SET `id` = ?,`title` = ?,`details` = ?,`dueDate` = ?,`priority` = ?,`isCompleted` = ?,`completedAt` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmpDetails: String? = entity.details
        if (_tmpDetails == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpDetails)
        }
        val _tmpDueDate: LocalDate? = entity.dueDate
        val _tmp: String? = __converters.fromLocalDate(_tmpDueDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        statement.bindLong(5, entity.priority.toLong())
        val _tmp_1: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(6, _tmp_1.toLong())
        val _tmpCompletedAt: Instant? = entity.completedAt
        val _tmp_2: Long? = __converters.fromInstant(_tmpCompletedAt)
        if (_tmp_2 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_2)
        }
        val _tmp_3: Long? = __converters.fromInstant(entity.createdAt)
        if (_tmp_3 == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmp_3)
        }
        val _tmp_4: Long? = __converters.fromInstant(entity.updatedAt)
        if (_tmp_4 == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmp_4)
        }
        statement.bindText(10, entity.id)
      }
    })
  }

  public override suspend fun upsert(task: TaskEntity): Unit = performSuspending(__db, false, true)
      { _connection ->
    __upsertAdapterOfTaskEntity.upsert(_connection, task)
  }

  public override fun observeAll(): Flow<List<TaskEntity>> {
    val _sql: String =
        "SELECT * FROM tasks ORDER BY isCompleted, dueDate IS NULL, dueDate, priority DESC"
    return createFlow(__db, false, arrayOf("tasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDetails: Int = getColumnIndexOrThrow(_stmt, "details")
        val _columnIndexOfDueDate: Int = getColumnIndexOrThrow(_stmt, "dueDate")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDetails: String?
          if (_stmt.isNull(_columnIndexOfDetails)) {
            _tmpDetails = null
          } else {
            _tmpDetails = _stmt.getText(_columnIndexOfDetails)
          }
          val _tmpDueDate: LocalDate?
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfDueDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfDueDate)
          }
          _tmpDueDate = __converters.toLocalDate(_tmp)
          val _tmpPriority: Int
          _tmpPriority = _stmt.getLong(_columnIndexOfPriority).toInt()
          val _tmpIsCompleted: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp_1 != 0
          val _tmpCompletedAt: Instant?
          val _tmp_2: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          _tmpCompletedAt = __converters.toInstant(_tmp_2)
          val _tmpCreatedAt: Instant
          val _tmp_3: Long?
          if (_stmt.isNull(_columnIndexOfCreatedAt)) {
            _tmp_3 = null
          } else {
            _tmp_3 = _stmt.getLong(_columnIndexOfCreatedAt)
          }
          val _tmp_4: Instant? = __converters.toInstant(_tmp_3)
          if (_tmp_4 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpCreatedAt = _tmp_4
          }
          val _tmpUpdatedAt: Instant
          val _tmp_5: Long?
          if (_stmt.isNull(_columnIndexOfUpdatedAt)) {
            _tmp_5 = null
          } else {
            _tmp_5 = _stmt.getLong(_columnIndexOfUpdatedAt)
          }
          val _tmp_6: Instant? = __converters.toInstant(_tmp_5)
          if (_tmp_6 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpUpdatedAt = _tmp_6
          }
          _item =
              TaskEntity(_tmpId,_tmpTitle,_tmpDetails,_tmpDueDate,_tmpPriority,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String) {
    val _sql: String = "DELETE FROM tasks WHERE id = ?"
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
