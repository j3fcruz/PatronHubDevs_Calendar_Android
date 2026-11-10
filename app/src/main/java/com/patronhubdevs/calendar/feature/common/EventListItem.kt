package com.patronhubdevs.calendar.feature.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventTime
import java.time.ZoneId
import java.util.Locale

@Composable
fun eventColor(event: Event): Color =
    event.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.primary

/** Human readable "when" line, e.g. "All day", "9:00 AM – 10:00 AM" or a date span. */
@Composable
fun eventTimeLabel(event: Event, zone: ZoneId, locale: Locale): String {
    val allDay = stringResource(R.string.all_day)
    return remember(event.time, zone, locale, allDay) {
        when (val t = event.time) {
            is EventTime.AllDay ->
                if (t.startDate == t.endDate) allDay
                else "${DateFormatters.shortMonthDay(t.startDate, locale)} – ${DateFormatters.shortMonthDay(t.endDate, locale)}"
            is EventTime.Timed -> {
                val s = t.start.atZone(zone)
                val e = t.end.atZone(zone)
                val start = DateFormatters.time(s.toLocalTime(), locale)
                val end = DateFormatters.time(e.toLocalTime(), locale)
                if (s.toLocalDate() == e.toLocalDate()) "$start – $end"
                else "$start – ${DateFormatters.shortMonthDay(e.toLocalDate(), locale)}, $end"
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListItem(
    event: Event,
    zone: ZoneId,
    locale: Locale,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(eventColor(event)),
            )
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = eventTimeLabel(event, zone, locale),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                event.location?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
