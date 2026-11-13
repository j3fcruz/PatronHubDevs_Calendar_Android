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

  private val __insertAdapterOfHolidayAreaEntity: EntityInsertAdapter<HolidayAreaEntity>

  private val __insertAdapterOfHolidayChangeHistoryEntity:
      EntityInsertAdapter<HolidayChangeHistoryEntity>

  private val __converters: Converters = Converters()

  private val __upsertAdapterOfHolidaySourceEntity: EntityUpsertAdapter<HolidaySourceEntity>

  private val __upsertAdapterOfGeographicAreaEntity: EntityUpsertAdapter<GeographicAreaEntity>

  private val __upsertAdapterOfHolidayEntity: EntityUpsertAdapter<HolidayEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfHolidayAreaEntity = object : EntityInsertAdapter<HolidayAreaEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `holiday_areas` (`holidayId`,`areaId`) VALUES (?,?)"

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
    this.__upsertAdapterOfHolidaySourceEntity = EntityUpsertAdapter<HolidaySourceEntity>(object :
        EntityInsertAdapter<HolidaySourceEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `holiday_sources` (`id`,`issuingAuthority`,`documentId`,`url`,`publishedDate`,`retrievedAt`,`title`,`signedDate`,`sha256`,`retrievalMethod`) VALUES (?,?,?,?,?,?,?,?,?,?)"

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
        val _tmpTitle: String? = entity.title
        if (_tmpTitle == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpTitle)
        }
        val _tmpSignedDate: LocalDate? = entity.signedDate
        val _tmp_2: String? = __converters.fromLocalDate(_tmpSignedDate)
        if (_tmp_2 == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmp_2)
        }
        val _tmpSha256: String? = entity.sha256
        if (_tmpSha256 == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpSha256)
        }
        val _tmpRetrievalMethod: String? = entity.retrievalMethod
        if (_tmpRetrievalMethod == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpRetrievalMethod)
        }
      }
    }, object : EntityDeleteOrUpdateAdapter<HolidaySourceEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `holiday_sources` SET `id` = ?,`issuingAuthority` = ?,`documentId` = ?,`url` = ?,`publishedDate` = ?,`retrievedAt` = ?,`title` = ?,`signedDate` = ?,`sha256` = ?,`retrievalMethod` = ? WHERE `id` = ?"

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
        val _tmpTitle: String? = entity.title
        if (_tmpTitle == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpTitle)
        }
        val _tmpSignedDate: LocalDate? = entity.signedDate
        val _tmp_2: String? = __converters.fromLocalDate(_tmpSignedDate)
        if (_tmp_2 == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmp_2)
        }
        val _tmpSha256: String? = entity.sha256
        if (_tmpSha256 == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpSha256)
        }
        val _tmpRetrievalMethod: String? = entity.retrievalMethod
        if (_tmpRetrievalMethod == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpRetrievalMethod)
        }
        statement.bindText(11, entity.id)
      }
    })
    this.__upsertAdapterOfGeographicAreaEntity = EntityUpsertAdapter<GeographicAreaEntity>(object :
        EntityInsertAdapter<GeographicAreaEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `geographic_areas` (`id`,`scope`,`name`,`filipinoName`,`parentId`) VALUES (?,?,?,?,?)"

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
    }, object : EntityDeleteOrUpdateAdapter<GeographicAreaEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `geographic_areas` SET `id` = ?,`scope` = ?,`name` = ?,`filipinoName` = ?,`parentId` = ? WHERE `id` = ?"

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
        statement.bindText(6, entity.id)
      }
    })
    this.__upsertAdapterOfHolidayEntity = EntityUpsertAdapter<HolidayEntity>(object :
        EntityInsertAdapter<HolidayEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `holidays` (`id`,`date`,`officialName`,`filipinoName`,`category`,`scope`,`verificationStatus`,`proclamationNumber`,`sourceId`,`lastVerifiedAt`,`datasetVersion`) VALUES (?,?,?,?,?,?,?,?,?,?,?)"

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
    }, object : EntityDeleteOrUpdateAdapter<HolidayEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `holidays` SET `id` = ?,`date` = ?,`officialName` = ?,`filipinoName` = ?,`category` = ?,`scope` = ?,`verificationStatus` = ?,`proclamationNumber` = ?,`sourceId` = ?,`lastVerifiedAt` = ?,`datasetVersion` = ? WHERE `id` = ?"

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
        statement.bindText(12, entity.id)
      }
    })
  }

  public override suspend fun insertAreaLinks(links: List<HolidayAreaEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHolidayAreaEntity.insert(_connection, links)
  }

  public override suspend fun insertHistory(entries: List<HolidayChangeHistoryEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHolidayChangeHistoryEntity.insert(_connection, entries)
  }

  public override suspend fun upsertSources(sources: List<HolidaySourceEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfHolidaySourceEntity.upsert(_connection, sources)
  }

  public override suspend fun upsertAreas(areas: List<GeographicAreaEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfGeographicAreaEntity.upsert(_connection, areas)
  }

  public override suspend fun upsertHolidays(holidays: List<HolidayEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfHolidayEntity.upsert(_connection, holidays)
  }

  public override fun observeAllHolidays(): Flow<List<HolidayEntity>> {
    val _sql: String = "SELECT * FROM holidays"
    return createFlow(__db, false, arrayOf("holidays")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.toLocalDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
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
          val _tmp_2: String?
          if (_stmt.isNull(_columnIndexOfCategory)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfCategory)
          }
          val _tmp_3: HolidayCategory? = __converters.toHolidayCategory(_tmp_2)
          if (_tmp_3 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.HolidayCategory', but it was NULL.")
          } else {
            _tmpCategory = _tmp_3
          }
          val _tmpScope: GeographicScope
          val _tmp_4: String?
          if (_stmt.isNull(_columnIndexOfScope)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getText(_columnIndexOfScope)
          }
          val _tmp_5: GeographicScope? = __converters.toGeographicScope(_tmp_4)
          if (_tmp_5 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.GeographicScope', but it was NULL.")
          } else {
            _tmpScope = _tmp_5
          }
          val _tmpVerificationStatus: VerificationStatus
          val _tmp_6: String?
          if (_stmt.isNull(_columnIndexOfVerificationStatus)) {
            _tmp_6 = null
          } else {
            _tmp_6 = _stmt.getText(_columnIndexOfVerificationStatus)
          }
          val _tmp_7: VerificationStatus? = __converters.toVerificationStatus(_tmp_6)
          if (_tmp_7 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.VerificationStatus', but it was NULL.")
          } else {
            _tmpVerificationStatus = _tmp_7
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
          val _tmp_8: Long?
          if (_stmt.isNull(_columnIndexOfLastVerifiedAt)) {
            _tmp_8 = null
          } else {
            _tmp_8 = _stmt.getLong(_columnIndexOfLastVerifiedAt)
          }
          _tmpLastVerifiedAt = __converters.toInstant(_tmp_8)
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

  public override suspend fun getAllHolidays(): List<HolidayEntity> {
    val _sql: String = "SELECT * FROM holidays"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.toLocalDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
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
          val _tmp_2: String?
          if (_stmt.isNull(_columnIndexOfCategory)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfCategory)
          }
          val _tmp_3: HolidayCategory? = __converters.toHolidayCategory(_tmp_2)
          if (_tmp_3 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.HolidayCategory', but it was NULL.")
          } else {
            _tmpCategory = _tmp_3
          }
          val _tmpScope: GeographicScope
          val _tmp_4: String?
          if (_stmt.isNull(_columnIndexOfScope)) {
            _tmp_4 = null
          } else {
            _tmp_4 = _stmt.getText(_columnIndexOfScope)
          }
          val _tmp_5: GeographicScope? = __converters.toGeographicScope(_tmp_4)
          if (_tmp_5 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.GeographicScope', but it was NULL.")
          } else {
            _tmpScope = _tmp_5
          }
          val _tmpVerificationStatus: VerificationStatus
          val _tmp_6: String?
          if (_stmt.isNull(_columnIndexOfVerificationStatus)) {
            _tmp_6 = null
          } else {
            _tmp_6 = _stmt.getText(_columnIndexOfVerificationStatus)
          }
          val _tmp_7: VerificationStatus? = __converters.toVerificationStatus(_tmp_6)
          if (_tmp_7 == null) {
            error("Expected NON-NULL 'com.patronhubdevs.calendar.domain.holidays.VerificationStatus', but it was NULL.")
          } else {
            _tmpVerificationStatus = _tmp_7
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
          val _tmp_8: Long?
          if (_stmt.isNull(_columnIndexOfLastVerifiedAt)) {
            _tmp_8 = null
          } else {
            _tmp_8 = _stmt.getLong(_columnIndexOfLastVerifiedAt)
          }
          _tmpLastVerifiedAt = __converters.toInstant(_tmp_8)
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

  public override fun observeAllHolidayAreas(): Flow<List<HolidayAreaEntity>> {
    val _sql: String = "SELECT * FROM holiday_areas"
    return createFlow(__db, false, arrayOf("holiday_areas")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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

  public override fun observeAllSources(): Flow<List<HolidaySourceEntity>> {
    val _sql: String = "SELECT * FROM holiday_sources"
    return createFlow(__db, false, arrayOf("holiday_sources")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfIssuingAuthority: Int = getColumnIndexOrThrow(_stmt, "issuingAuthority")
        val _columnIndexOfDocumentId: Int = getColumnIndexOrThrow(_stmt, "documentId")
        val _columnIndexOfUrl: Int = getColumnIndexOrThrow(_stmt, "url")
        val _columnIndexOfPublishedDate: Int = getColumnIndexOrThrow(_stmt, "publishedDate")
        val _columnIndexOfRetrievedAt: Int = getColumnIndexOrThrow(_stmt, "retrievedAt")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfSignedDate: Int = getColumnIndexOrThrow(_stmt, "signedDate")
        val _columnIndexOfSha256: Int = getColumnIndexOrThrow(_stmt, "sha256")
        val _columnIndexOfRetrievalMethod: Int = getColumnIndexOrThrow(_stmt, "retrievalMethod")
        val _result: MutableList<HolidaySourceEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HolidaySourceEntity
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
          val _tmpTitle: String?
          if (_stmt.isNull(_columnIndexOfTitle)) {
            _tmpTitle = null
          } else {
            _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          }
          val _tmpSignedDate: LocalDate?
          val _tmp_2: String?
          if (_stmt.isNull(_columnIndexOfSignedDate)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfSignedDate)
          }
          _tmpSignedDate = __converters.toLocalDate(_tmp_2)
          val _tmpSha256: String?
          if (_stmt.isNull(_columnIndexOfSha256)) {
            _tmpSha256 = null
          } else {
            _tmpSha256 = _stmt.getText(_columnIndexOfSha256)
          }
          val _tmpRetrievalMethod: String?
          if (_stmt.isNull(_columnIndexOfRetrievalMethod)) {
            _tmpRetrievalMethod = null
          } else {
            _tmpRetrievalMethod = _stmt.getText(_columnIndexOfRetrievalMethod)
          }
          _item =
              HolidaySourceEntity(_tmpId,_tmpIssuingAuthority,_tmpDocumentId,_tmpUrl,_tmpPublishedDate,_tmpRetrievedAt,_tmpTitle,_tmpSignedDate,_tmpSha256,_tmpRetrievalMethod)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeHistory(holidayId: String): Flow<List<HolidayChangeHistoryEntity>> {
    val _sql: String =
        "SELECT * FROM holiday_change_history WHERE holidayId = ? ORDER BY changedAt DESC, id DESC"
    return createFlow(__db, false, arrayOf("holiday_change_history")) { _connection ->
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

  public override suspend fun getHistoryRows(): List<HistoryRow> {
    val _sql: String = "SELECT holidayId, changeType, newJson FROM holiday_change_history"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfHolidayId: Int = 0
        val _columnIndexOfChangeType: Int = 1
        val _columnIndexOfNewJson: Int = 2
        val _result: MutableList<HistoryRow> = mutableListOf()
        while (_stmt.step()) {
          val _item: HistoryRow
          val _tmpHolidayId: String
          _tmpHolidayId = _stmt.getText(_columnIndexOfHolidayId)
          val _tmpChangeType: String
          _tmpChangeType = _stmt.getText(_columnIndexOfChangeType)
          val _tmpNewJson: String?
          if (_stmt.isNull(_columnIndexOfNewJson)) {
            _tmpNewJson = null
          } else {
            _tmpNewJson = _stmt.getText(_columnIndexOfNewJson)
          }
          _item = HistoryRow(_tmpHolidayId,_tmpChangeType,_tmpNewJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAreaLinks(holidayId: String) {
    val _sql: String = "DELETE FROM holiday_areas WHERE holidayId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, holidayId)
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
