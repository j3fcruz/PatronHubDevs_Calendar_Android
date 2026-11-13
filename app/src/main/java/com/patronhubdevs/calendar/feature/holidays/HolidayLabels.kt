package com.patronhubdevs.calendar.feature.holidays

import androidx.annotation.StringRes
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.HolidayCategory
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus

@StringRes
fun HolidayCategory.labelRes(): Int = when (this) {
    HolidayCategory.REGULAR -> R.string.category_regular
    HolidayCategory.SPECIAL_NON_WORKING -> R.string.category_special_non_working
    HolidayCategory.SPECIAL_WORKING -> R.string.category_special_working
    HolidayCategory.ADDITIONAL_SPECIAL_NON_WORKING -> R.string.category_additional_special_non_working
}

@StringRes
fun VerificationStatus.labelRes(): Int = when (this) {
    VerificationStatus.OFFICIAL -> R.string.status_official
    VerificationStatus.PENDING_VERIFICATION -> R.string.status_pending
    VerificationStatus.CORRECTED -> R.string.status_corrected
    VerificationStatus.CANCELLED -> R.string.status_cancelled
}

@StringRes
fun GeographicScope.labelRes(): Int = when (this) {
    GeographicScope.NATIONAL -> R.string.scope_national
    GeographicScope.REGIONAL -> R.string.scope_regional
    GeographicScope.PROVINCIAL -> R.string.scope_provincial
    GeographicScope.CITY -> R.string.scope_city
    GeographicScope.MUNICIPALITY -> R.string.scope_municipality
    GeographicScope.BARANGAY -> R.string.scope_barangay
}

/** Only https links from the dataset are ever opened. */
fun String?.isSafeHttpsUrl(): Boolean = this != null && startsWith("https://") && length <= 500
