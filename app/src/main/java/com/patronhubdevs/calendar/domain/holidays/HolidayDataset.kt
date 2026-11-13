package com.patronhubdevs.calendar.domain.holidays

import java.time.LocalDate

enum class Channel(val wire: String) { PRODUCTION("production"), DEV("dev") }

enum class ChangeType { ADDED, CORRECTED, CANCELLED }

data class DatasetMeta(
    val version: String,
    val publishedAt: String,
    val coverageFrom: LocalDate,
    val coverageTo: LocalDate,
)

data class ReleaseInfo(
    val channel: Channel,
    val reviewedBy: String?,
    val reviewedAt: String?,
    val approvalsSha256: String?,
    val keyId: String,
)

data class AreaRecord(
    val id: String,
    val scope: GeographicScope,
    val name: String,
    val filipinoName: String?,
    val parentId: String?,
)

data class SourceRecord(
    val id: String,
    val number: String,
    val series: Int,
    val title: String,
    val issuingAuthority: String,
    val signedDate: LocalDate,
    val url: String,
    val retrievedAt: String,
    val sha256: String,
    val retrievalMethod: String,
)

data class PreviousValues(val date: LocalDate, val name: String, val category: HolidayCategory)

data class ChangeRecord(
    val type: ChangeType,
    val sourceId: String,
    val effectiveDate: LocalDate?,
    val previous: PreviousValues?,
    val note: String?,
)

data class HolidayRecord(
    val id: String,
    val date: LocalDate,
    val name: String,
    val filipinoName: String?,
    val category: HolidayCategory,
    val scope: GeographicScope,
    val areaIds: List<String>,
    val proclamationNumber: String,
    val sourceId: String,
    val status: VerificationStatus,
    val lastVerifiedAt: String?,
    val changes: List<ChangeRecord>,
)

data class HolidayDataset(
    val schemaVersion: Int,
    val meta: DatasetMeta,
    val release: ReleaseInfo,
    val areas: List<AreaRecord>,
    val sources: List<SourceRecord>,
    val holidays: List<HolidayRecord>,
)

/** Why a dataset was refused. Messages never include dataset content beyond field paths. */
sealed class DatasetRejection(message: String) : Exception(message) {
    class TooLarge : DatasetRejection("dataset exceeds size limit")
    class MalformedSignature(detail: String) : DatasetRejection("malformed signature: $detail")
    class InvalidSignature : DatasetRejection("signature verification failed")
    class Malformed(detail: String) : DatasetRejection("malformed dataset: $detail")
    class UnsupportedSchema(val found: Long?) : DatasetRejection("unsupported schema version $found")
    class ChannelNotAllowed(val channel: Channel) : DatasetRejection("dataset channel '${channel.wire}' is not accepted by this build")
    class KeyMismatch : DatasetRejection("release.keyId does not match the verifying key")
    class Invalid(val errors: List<String>) : DatasetRejection("dataset failed validation: ${errors.take(5).joinToString("; ")}")
    class Downgrade(val installed: String, val candidate: String) : DatasetRejection("dataset $candidate is not newer than installed $installed")
}
