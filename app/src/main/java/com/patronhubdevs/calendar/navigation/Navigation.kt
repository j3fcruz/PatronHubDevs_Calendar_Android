package com.patronhubdevs.calendar.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.patronhubdevs.calendar.R
import java.time.LocalDate

/** Destinations shown in the bottom bar. Tasks, Holidays and Settings are added in later phases. */
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    CALENDAR("calendar", R.string.nav_calendar, Icons.Filled.DateRange),
    AGENDA("agenda", R.string.nav_agenda, Icons.AutoMirrored.Filled.List),
    HOLIDAYS("holidays", R.string.nav_holidays, Icons.Filled.Star),
}

object Routes {
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val ARG_HOLIDAY_ID = "holidayId"
    const val HOLIDAY_DETAIL_PATTERN = "holiday/{$ARG_HOLIDAY_ID}"
    fun holidayDetail(id: String) = "holiday/$id"
    const val ARG_EVENT_ID = "eventId"
    const val ARG_DATE = "date"
    const val EDITOR_PATTERN = "editor?$ARG_EVENT_ID={$ARG_EVENT_ID}&$ARG_DATE={$ARG_DATE}"

    /** Route to the editor: pass [eventId] to edit, or [date] to pre-select a day for a new event. */
    fun editor(eventId: String? = null, date: LocalDate? = null): String {
        val params = buildList {
            if (eventId != null) add("$ARG_EVENT_ID=$eventId")
            if (date != null) add("$ARG_DATE=$date")
        }
        return if (params.isEmpty()) "editor" else "editor?" + params.joinToString("&")
    }
}
