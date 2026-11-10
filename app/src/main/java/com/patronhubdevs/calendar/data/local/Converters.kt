package com.patronhubdevs.calendar.data.local

import androidx.room.TypeConverter
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.HolidayCategory
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Storage formats:
 *  - LocalDate  -> ISO-8601 text ("2026-11-09"); sorts and compares correctly as text.
 *  - Instant    -> epoch milliseconds.
 *  - ZoneId     -> region id text ("Asia/Manila").
 *  - enums      -> constant name.
 */
class Converters {
    @TypeConverter fun fromLocalDate(value: LocalDate?): String? = value?.toString()
    @TypeConverter fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()
    @TypeConverter fun toInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter fun fromZoneId(value: ZoneId?): String? = value?.id
    @TypeConverter fun toZoneId(value: String?): ZoneId? = value?.let(ZoneId::of)

    @TypeConverter fun fromLocalDateList(value: List<LocalDate>?): String? =
        value?.joinToString(separator = ",") { it.toString() }

    @TypeConverter fun toLocalDateList(value: String?): List<LocalDate>? =
        value?.split(',')?.filter { it.isNotBlank() }?.map(LocalDate::parse)

    @TypeConverter fun fromHolidayCategory(value: HolidayCategory?): String? = value?.name
    @TypeConverter fun toHolidayCategory(value: String?): HolidayCategory? = value?.let(HolidayCategory::valueOf)

    @TypeConverter fun fromVerificationStatus(value: VerificationStatus?): String? = value?.name
    @TypeConverter fun toVerificationStatus(value: String?): VerificationStatus? = value?.let(VerificationStatus::valueOf)

    @TypeConverter fun fromGeographicScope(value: GeographicScope?): String? = value?.name
    @TypeConverter fun toGeographicScope(value: String?): GeographicScope? = value?.let(GeographicScope::valueOf)
}
