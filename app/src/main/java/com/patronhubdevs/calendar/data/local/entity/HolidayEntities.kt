package com.patronhubdevs.calendar.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.HolidayCategory
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus
import java.time.Instant
import java.time.LocalDate

/** Region/province/city/municipality/barangay tree. Parent rows cannot be deleted while children exist. */
@Entity(
    tableName = "geographic_areas",
    foreignKeys = [
        ForeignKey(
            entity = GeographicAreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("parentId"), Index("scope")],
)
data class GeographicAreaEntity(
    @PrimaryKey val id: String,
    val scope: GeographicScope,
    val name: String,
    val filipinoName: String?,
    val parentId: String?,
)

/** Where a holiday declaration came from (issuing body, document, URL). */
@Entity(tableName = "holiday_sources")
data class HolidaySourceEntity(
    @PrimaryKey val id: String,
    val issuingAuthority: String,
    val documentId: String?,
    val url: String?,
    val publishedDate: LocalDate?,
    val retrievedAt: Instant?,
    /** Added in schema v2: document title, date signed, SHA-256 of the retrieved document, retrieval method. */
    val title: String?,
    val signedDate: LocalDate?,
    val sha256: String?,
    val retrievalMethod: String?,
)

@Entity(
    tableName = "holidays",
    foreignKeys = [
        ForeignKey(
            entity = HolidaySourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("date"), Index("scope"), Index("sourceId"), Index("verificationStatus")],
)
data class HolidayEntity(
    @PrimaryKey val id: String,
    val date: LocalDate,
    val officialName: String,
    val filipinoName: String?,
    val category: HolidayCategory,
    val scope: GeographicScope,
    val verificationStatus: VerificationStatus,
    val proclamationNumber: String?,
    val sourceId: String?,
    val lastVerifiedAt: Instant?,
    val datasetVersion: String,
)

/** Which areas a non-national holiday applies to. */
@Entity(
    tableName = "holiday_areas",
    primaryKeys = ["holidayId", "areaId"],
    foreignKeys = [
        ForeignKey(
            entity = HolidayEntity::class,
            parentColumns = ["id"],
            childColumns = ["holidayId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = GeographicAreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("areaId")],
)
data class HolidayAreaEntity(
    val holidayId: String,
    val areaId: String,
)

/** Append-only audit trail. No foreign key on purpose: history must outlive the holiday row. */
@Entity(tableName = "holiday_change_history", indices = [Index("holidayId"), Index("changedAt")])
data class HolidayChangeHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val holidayId: String,
    /** ADDED, CORRECTED, CANCELLED, REMOVED. */
    val changeType: String,
    val previousJson: String?,
    val newJson: String?,
    val datasetVersion: String,
    val changedAt: Instant,
)

/** One row per synchronized feed (e.g. "holidays"). */
@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val feedId: String,
    val datasetVersion: String?,
    val etag: String?,
    val lastModified: String?,
    val lastAttemptAt: Instant?,
    val lastSuccessAt: Instant?,
    val lastError: String?,
    /** Added in schema v2: SHA-256 and release channel of the installed holiday dataset. */
    val datasetSha256: String?,
    val datasetChannel: String?,
    /** Added in schema v3: when the current dataset was installed. lastSuccessAt now means 'last successful network check'. */
    val datasetInstalledAt: Instant?,
)

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val name: String,
    val value: String,
    val updatedAt: Instant,
)
