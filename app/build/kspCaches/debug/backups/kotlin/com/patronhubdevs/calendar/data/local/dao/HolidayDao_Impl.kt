package com.patronhubdevs.calendar.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.patronhubdevs.calendar.`data`.local.Converters
import com.patronhubdevs.calendar.`data`.local.entity.GeographicAreaEntity
import com.patronhubdevs.calendar.`data`.local.entity.HolidayAreaEntity
import com.patronhubdevs.calendar.`data`.local.entity.HolidayChangeHistoryEntity
import com.patronhubdevs.calendar.`data`.local.entity.HolidayEntity
import com.patronhubdevs.calendar.`data`.local.entity.HolidaySourceEntity
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.HolidayCategory
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus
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
public class HolidayDao_Impl(
  __db: RoomDatabase,
) : HolidayDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfHolidaySourceEntity: EntityInsertAdapter<HolidaySourceEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfGeographicAreaEntity: EntityInsertAdapter<GeographicAreaEntity>

  private val __insertAdapterOfHolidayEntity: EntityInsertAdapter<HolidayEntity>

  private val __insertAdapterOfHolidayAreaEntity: EntityInsertAdapter<HolidayAreaEntity>

  private val __insertAdapterOfHolidayChangeHistoryEntity:
      EntityInsertAdapter<HolidayChangeHistoryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfHolidaySourceEntity = object : EntityInsertAdapter<HolidaySourceEntity>()
        {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `holiday_sources` (`id`,`issuingAuthority`,`documentId`,`url`,`publishedDate`,`retrievedAt`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HolidaySourceEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.issuingAuthority)
        val _tmpDocumentId: String? = entity.documentId
        if (_tmpDocumentId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpDocumentId)
        }
        val _tmpUrl: String? = entity.url
        if (_tmpUrl == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpUrl)
        }
        val _tmpPublishedDate: LocalDate? = entity.publishedDate
        val _tmp: String? = __converters.fromLocalDate(_tmpPublishedDate)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmp)
        }
        val _tmpRetrievedAt: Instant? = entity.retrievedAt
        val _tmp_1: Long? = __converters.fromInstant(_tmpRetrievedAt)
        if (_tmp_1 == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp_1)
        }
      }
    }
    this.__insertAdapterOfGeographicAreaEntity = object :
        EntityInsertAdapter<GeographicAreaEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `geographic_areas` (`id`,`scope`,`name`,`filipinoName`,`parentId`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GeographicAreaEntity) {
        statement.bindText(1, entity.id)
        val _tmp: String? = __converters.fromGeographicScope(entity.scope)
        if (_tmp == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmp)
        }
        statement.bindText(3, entity.name)
        val _tmpFilipinoName: String? = entity.filipinoName
        if (_tmpFilipinoName == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpFilipinoName)
        }
        val _tmpParentId: String? = entity.parentId
        if (_tmpParentId == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpParentId)
        }
      }
    }
    this.__insertAdapterOfHolidayEntity = object : EntityInsertAdapter<HolidayEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `holidays` (`id`,`date`,`officialName`,`filipinoName`,`category`,`scope`,`verificationStatus`,`proclamationNumber`,`sourceId`,`lastVerifiedAt`,`datasetVersion`) VALUES (?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HolidayEntity) {
        statement.bindText(1, entity.id)
        val _tmp: String? = __converters.fromLocalDate(entity.date)
        if (_tmp == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmp)
        }
        statement.bindText(3, entity.officialName)
        val _tmpFilipinoName: String? = entity.filipinoName
        if (_tmpFilipinoName == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpFilipinoName)
        }
        val _tmp_1: String? = __converters.fromHolidayCategory(entity.category)
        if (_tmp_1 == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmp_1)
        }
        val _tmp_2: String? = __converters.fromGeographicScope(entity.scope)
        if (_tmp_2 == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmp_2)
        }
        val _tmp_3: String? = __converters.fromVerificationStatus(entity.verificationStatus)
        if (_tmp_3 == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmp_3)
        }
        val _tmpProclamationNumber: String? = entity.proclamationNumber
        if (_tmpProclamationNumber == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpProclamationNumber)
        }
        val _tmpSourceId: String? = entity.sourceId
        if (_tmpSourceId == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpSourceId)
        }
        val _tmpLastVerifiedAt: Instant? = entity.lastVerifiedAt
        val _tmp_4: Long? = __converters.fromInstant(_tmpLastVerifiedAt)
        if (_tmp_4 == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmp_4)
        }
        statement.bindText(11, entity.datasetVersion)
      }
    }
    this.__insertAdapterOfHolidayAreaEntity = object : EntityInsertAdapter<HolidayAreaEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `holiday_areas` (`holidayId`,`areaId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HolidayAreaEntity) {
        statement.bindText(1, entity.holidayId)
        statement.bindText(2, entity.areaId)
      }
    }
    this.__insertAdapterOfHolidayChangeHistoryEntity = object :
        EntityInsertAdapter<HolidayChangeHistoryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `holiday_change_history` (`id`,`holidayId`,`changeType`,`previousJson`,`newJson`,`datasetVersion`,`changedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HolidayChangeHistoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.holidayId)
        statement.bindText(3, entity.changeType)
        val _tmpPreviousJson: String? = entity.previousJson
        if (_tmpPreviousJson == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpPreviousJson)
        }
        val _tmpNewJson: String? = entity.newJson
        if (_tmpNewJson == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpNewJson)
        }
        statement.bindText(6, entity.datasetVersion)
        val _tmp: Long? = __converters.fromInstant(entity.changedAt)
        if (_tmp == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp)
        }
      }
    }
  }

  public override suspend fun insertSources(sources: List<HolidaySourceEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHolidaySourceEntity.insert(_connection, sources)
  }

  public override suspend fun insertAreas(areas: List<GeographicAreaEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfGeographicAreaEntity.insert(_connection, areas)
  }

  public override suspend fun insertHolidays(holidays: List<HolidayEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHolidayEntity.insert(_connection, holidays)
  }

  public override suspend fun insertHolidayAreas(links: List<HolidayAreaEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHolidayAreaEntity.insert(_connection, links)
  }

  public override suspend fun insertHistory(entry: HolidayChangeHistoryEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHolidayChangeHistoryEntity.insert(_connection, entry)
  }

  public override fun observeBetween(first: LocalDate, last: LocalDate): Flow<List<HolidayEntity>> {
    val _sql: String =
        "SELECT * FROM holidays WHERE date >= ? AND date <= ? ORDER BY date, officialName"
    return createFlow(__db, false, arrayOf("holidays")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String? = __converters.fromLocalDate(first)
        if (_tmp == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, _tmp)
        }
        _argIndex = 2
        val _tmp_1: String? = __converters.fromLocalDate(last)
        if (_tmp_1 == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, _tmp_1)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfOfficialName: Int = getColumnIndexOrThrow(_stmt, "officialName")
        val _columnIndexOfFilipinoName: Int = getColumnIndexOrThrow(_stmt, "filipinoName")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfScope: Int = getColumnIndexOrThrow(_stmt, "scope")
        val _columnIndexOfVerificationStatus: Int = getColumnIndexOrThrow(_stmt,
            "verificationStatus")
        val _columnIndexOfProclamationNumber: Int = getColumnIndexOrThrow(_stmt,
            "proclamationNumber")
        val _columnIndexOfSourceId: Int = getColumnIndexOrThrow(_stmt, "sourceId")
        val _columnIndexOfLastVerifiedAt: Int = getColumnIndexOrThrow(_stmt, "lastVerifiedAt")
        val _columnIndexOfDatasetVersion: Int = getColumnIndexOrThrow(_stmt, "datasetVersion")
        val _result: MutableList<HolidayEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HolidayEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpDate: LocalDate
          val _tmp_2: String?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfDate)
          }
          val _tmp_3: LocalDate? = __converters.toLocalDate(_tmp_2)
          if (_tmp_3 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_3
          }
          val _tmpOfficialName: String
          _tmpOfficialName = _stmt.getText(_columnIndexOfOfficialName)
          val _tmpFilipinoName: String?
          if (_stmt.isNull(_columnIndexOfFilipinoName)) {
            _tmpFilipinoName = null
          } else {
            _tmpFilipinoName = _stmt.getText(_columnIndexOfFilipinoName)
          }
          val _tmpCategory: HolidayCategory
          val _tmp_4: String?
          if (_stmt.isNull(_columnIndexOfCategory)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getText(_columnIndexOfCategory)
          }
          val _tmp_5: HolidayCategory? = __converters.toHolidayCategory(_tmp_4)
          if (_tmp_5 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.HolidayCategory', but it was NULL.")
          } else {
            _tmpCategory = _tmp_5
          }
          val _tmpScope: GeographicScope
          val _tmp_6: String?
          if (_stmt.isNull(_columnIndexOfScope)) {
            _tmp_6 = null
          } else {
            _tmp_6 = _stmt.getText(_columnIndexOfScope)
          }
          val _tmp_7: GeographicScope? = __converters.toGeographicScope(_tmp_6)
          if (_tmp_7 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.GeographicScope', but it was NULL.")
          } else {
            _tmpScope = _tmp_7
          }
          val _tmpVerificationStatus: VerificationStatus
          val _tmp_8: String?
          if (_stmt.isNull(_columnIndexOfVerificationStatus)) {
            _tmp_8 = null
          } else {
            _tmp_8 = _stmt.getText(_columnIndexOfVerificationStatus)
          }
          val _tmp_9: VerificationStatus? = __converters.toVerificationStatus(_tmp_8)
          if (_tmp_9 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.VerificationStatus', but it was NULL.")
          } else {
            _tmpVerificationStatus = _tmp_9
          }
          val _tmpProclamationNumber: String?
          if (_stmt.isNull(_columnIndexOfProclamationNumber)) {
            _tmpProclamationNumber = null
          } else {
            _tmpProclamationNumber = _stmt.getText(_columnIndexOfProclamationNumber)
          }
          val _tmpSourceId: String?
          if (_stmt.isNull(_columnIndexOfSourceId)) {
            _tmpSourceId = null
          } else {
            _tmpSourceId = _stmt.getText(_columnIndexOfSourceId)
          }
          val _tmpLastVerifiedAt: Instant?
          val _tmp_10: Long?
          if (_stmt.isNull(_columnIndexOfLastVerifiedAt)) {
            _tmp_10 = null
          } else {
            _tmp_10 = _stmt.getLong(_columnIndexOfLastVerifiedAt)
          }
          _tmpLastVerifiedAt = __converters.toInstant(_tmp_10)
          val _tmpDatasetVersion: String
          _tmpDatasetVersion = _stmt.getText(_columnIndexOfDatasetVersion)
          _item =
              HolidayEntity(_tmpId,_tmpDate,_tmpOfficialName,_tmpFilipinoName,_tmpCategory,_tmpScope,_tmpVerificationStatus,_tmpProclamationNumber,_tmpSourceId,_tmpLastVerifiedAt,_tmpDatasetVersion)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAreas(): Flow<List<GeographicAreaEntity>> {
    val _sql: String = "SELECT * FROM geographic_areas ORDER BY scope, name"
    return createFlow(__db, false, arrayOf("geographic_areas")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfScope: Int = getColumnIndexOrThrow(_stmt, "scope")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfFilipinoName: Int = getColumnIndexOrThrow(_stmt, "filipinoName")
        val _columnIndexOfParentId: Int = getColumnIndexOrThrow(_stmt, "parentId")
        val _result: MutableList<GeographicAreaEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GeographicAreaEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpScope: GeographicScope
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfScope)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfScope)
          }
          val _tmp_1: GeographicScope? = __converters.toGeographicScope(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.GeographicScope', but it was NULL.")
          } else {
            _tmpScope = _tmp_1
          }
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpFilipinoName: String?
          if (_stmt.isNull(_columnIndexOfFilipinoName)) {
            _tmpFilipinoName = null
          } else {
            _tmpFilipinoName = _stmt.getText(_columnIndexOfFilipinoName)
          }
          val _tmpParentId: String?
          if (_stmt.isNull(_columnIndexOfParentId)) {
            _tmpParentId = null
          } else {
            _tmpParentId = _stmt.getText(_columnIndexOfParentId)
          }
          _item = GeographicAreaEntity(_tmpId,_tmpScope,_tmpName,_tmpFilipinoName,_tmpParentId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAreasForHoliday(holidayId: String): List<HolidayAreaEntity> {
    val _sql: String = "SELECT * FROM holiday_areas WHERE holidayId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, holidayId)
        val _columnIndexOfHolidayId: Int = getColumnIndexOrThrow(_stmt, "holidayId")
        val _columnIndexOfAreaId: Int = getColumnIndexOrThrow(_stmt, "areaId")
        val _result: MutableList<HolidayAreaEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HolidayAreaEntity
          val _tmpHolidayId: String
          _tmpHolidayId = _stmt.getText(_columnIndexOfHolidayId)
          val _tmpAreaId: String
          _tmpAreaId = _stmt.getText(_columnIndexOfAreaId)
          _item = HolidayAreaEntity(_tmpHolidayId,_tmpAreaId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSource(id: String): HolidaySourceEntity? {
    val _sql: String = "SELECT * FROM holiday_sources WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfIssuingAuthority: Int = getColumnIndexOrThrow(_stmt, "issuingAuthority")
        val _columnIndexOfDocumentId: Int = getColumnIndexOrThrow(_stmt, "documentId")
        val _columnIndexOfUrl: Int = getColumnIndexOrThrow(_stmt, "url")
        val _columnIndexOfPublishedDate: Int = getColumnIndexOrThrow(_stmt, "publishedDate")
        val _columnIndexOfRetrievedAt: Int = getColumnIndexOrThrow(_stmt, "retrievedAt")
        val _result: HolidaySourceEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpIssuingAuthority: String
          _tmpIssuingAuthority = _stmt.getText(_columnIndexOfIssuingAuthority)
          val _tmpDocumentId: String?
          if (_stmt.isNull(_columnIndexOfDocumentId)) {
            _tmpDocumentId = null
          } else {
            _tmpDocumentId = _stmt.getText(_columnIndexOfDocumentId)
          }
          val _tmpUrl: String?
          if (_stmt.isNull(_columnIndexOfUrl)) {
            _tmpUrl = null
          } else {
            _tmpUrl = _stmt.getText(_columnIndexOfUrl)
          }
          val _tmpPublishedDate: LocalDate?
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfPublishedDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfPublishedDate)
          }
          _tmpPublishedDate = __converters.toLocalDate(_tmp)
          val _tmpRetrievedAt: Instant?
          val _tmp_1: Long?
          if (_stmt.isNull(_columnIndexOfRetrievedAt)) {
            _tmp_1 = null
          } else {
            _tmp_1 = _stmt.getLong(_columnIndexOfRetrievedAt)
          }
          _tmpRetrievedAt = __converters.toInstant(_tmp_1)
          _result =
              HolidaySourceEntity(_tmpId,_tmpIssuingAuthority,_tmpDocumentId,_tmpUrl,_tmpPublishedDate,_tmpRetrievedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun historyFor(holidayId: String): List<HolidayChangeHistoryEntity> {
    val _sql: String =
        "SELECT * FROM holiday_change_history WHERE holidayId = ? ORDER BY changedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, holidayId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHolidayId: Int = getColumnIndexOrThrow(_stmt, "holidayId")
        val _columnIndexOfChangeType: Int = getColumnIndexOrThrow(_stmt, "changeType")
        val _columnIndexOfPreviousJson: Int = getColumnIndexOrThrow(_stmt, "previousJson")
        val _columnIndexOfNewJson: Int = getColumnIndexOrThrow(_stmt, "newJson")
        val _columnIndexOfDatasetVersion: Int = getColumnIndexOrThrow(_stmt, "datasetVersion")
        val _columnIndexOfChangedAt: Int = getColumnIndexOrThrow(_stmt, "changedAt")
        val _result: MutableList<HolidayChangeHistoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HolidayChangeHistoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHolidayId: String
          _tmpHolidayId = _stmt.getText(_columnIndexOfHolidayId)
          val _tmpChangeType: String
          _tmpChangeType = _stmt.getText(_columnIndexOfChangeType)
          val _tmpPreviousJson: String?
          if (_stmt.isNull(_columnIndexOfPreviousJson)) {
            _tmpPreviousJson = null
          } else {
            _tmpPreviousJson = _stmt.getText(_columnIndexOfPreviousJson)
          }
          val _tmpNewJson: String?
          if (_stmt.isNull(_columnIndexOfNewJson)) {
            _tmpNewJson = null
          } else {
            _tmpNewJson = _stmt.getText(_columnIndexOfNewJson)
          }
          val _tmpDatasetVersion: String
          _tmpDatasetVersion = _stmt.getText(_columnIndexOfDatasetVersion)
          val _tmpChangedAt: Instant
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfChangedAt)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfChangedAt)
          }
          val _tmp_1: Instant? = __converters.toInstant(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.Instant', but it was NULL.")
          } else {
            _tmpChangedAt = _tmp_1
          }
          _item =
              HolidayChangeHistoryEntity(_tmpId,_tmpHolidayId,_tmpChangeType,_tmpPreviousJson,_tmpNewJson,_tmpDatasetVersion,_tmpChangedAt)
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
