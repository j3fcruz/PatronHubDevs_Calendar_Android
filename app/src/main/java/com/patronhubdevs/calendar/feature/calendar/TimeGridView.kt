package com.patronhubdevs.calendar.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.patronhubdevs.calendar.core.designsystem.contentColorFor
import com.patronhubdevs.calendar.domain.calendar.DayEventLayout
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.feature.holidays.HolidayChip
import com.patronhubdevs.calendar.feature.common.DateFormatters
import com.patronhubdevs.calendar.feature.common.eventColor
import com.patronhubdevs.calendar.feature.common.eventTimeLabel
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

private val HOUR_HEIGHT = 56.dp
private val GUTTER_WIDTH = 48.dp
private const val MINUTES_PER_DAY = 24 * 60
private const val INITIAL_SCROLL_HOUR = 7

/**
 * Time grid used for both the week view (7 days) and the day view (1 day).
 * All-day events sit in a strip above the scrolling hour grid.
 */
@Composable
fun TimeGridView(
    days: List<LocalDate>,
    eventsByDate: Map<LocalDate, List<Event>>,
    today: LocalDate,
    selectedDate: LocalDate,
    zone: ZoneId,
    onDayClick: (LocalDate) -> Unit,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier,
    holidaysByDate: Map<LocalDate, List<Holiday>> = emptyMap(),
) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    val density = LocalDensity.current
    val scrollState = rememberScrollState(initial = with(density) { (HOUR_HEIGHT * INITIAL_SCROLL_HOUR).roundToPx() })
    val compact = days.size > 1

    Column(modifier) {
        DayHeaders(days, today, selectedDate, locale, onDayClick)
        AllDayStrip(days, eventsByDate, holidaysByDate, onEventClick, compact, locale.language)
        HorizontalDivider()
        Row(Modifier.fillMaxSize().verticalScroll(scrollState)) {
            HourGutter(locale)
            days.forEach { date ->
                DayColumn(
                    date = date,
                    events = eventsByDate[date].orEmpty(),
                    zone = zone,
                    locale = locale,
                    compact = compact,
                    onEventClick = onEventClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DayHeaders(
    days: List<LocalDate>,
    today: LocalDate,
    selectedDate: LocalDate,
    locale: Locale,
    onDayClick: (LocalDate) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Box(Modifier.width(GUTTER_WIDTH))
        days.forEach { date ->
            Column(
                modifier = Modifier.weight(1f).clickable { onDayClick(date) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = DateFormatters.weekdayShort(date.dayOfWeek, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clip(CircleShape)
                        .background(if (date == today) colors.primary else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = DateFormatters.dayOfMonth(date),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (date == selectedDate) FontWeight.Bold else FontWeight.Normal,
                        color = if (date == today) colors.onPrimary else colors.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun AllDayStrip(
    days: List<LocalDate>,
    eventsByDate: Map<LocalDate, List<Event>>,
    holidaysByDate: Map<LocalDate, List<Holiday>>,
    onEventClick: (Event) -> Unit,
    compact: Boolean,
    language: String,
) {
    val perDay = days.map { d -> eventsByDate[d].orEmpty().filter { it.isAllDay } }
    val holidaysPerDay = days.map { holidaysByDate[it].orEmpty() }
    if (perDay.all { it.isEmpty() } && holidaysPerDay.all { it.isEmpty() }) return
    val maxShown = if (compact) 2 else 4
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Box(Modifier.width(GUTTER_WIDTH))
        perDay.forEachIndexed { index, allDay ->
            Column(Modifier.weight(1f).padding(horizontal = 1.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                holidaysPerDay[index].take(maxShown).forEach { HolidayChip(it, language) }
                allDay.take(maxShown).forEach { event ->
                    val bg = eventColor(event)
                    Text(
                        text = event.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(bg)
                            .clickable { onEventClick(event) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColorFor(bg),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (allDay.size > maxShown) {
                    Text(
                        text = "+${allDay.size - maxShown}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun HourGutter(locale: Locale) {
    Column(Modifier.width(GUTTER_WIDTH)) {
        for (hour in 0 until 24) {
            Box(Modifier.height(HOUR_HEIGHT)) {
                if (hour > 0) {
                    Text(
                        text = DateFormatters.hourLabel(hour, locale),
                        modifier = Modifier.fillMaxWidth().offset(y = (-7).dp).padding(end = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayColumn(
    date: LocalDate,
    events: List<Event>,
    zone: ZoneId,
    locale: Locale,
    compact: Boolean,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val byId = remember(events) { events.associateBy { it.id } }
    val positioned = remember(events, date, zone) {
        DayEventLayout.layout(events.mapNotNull { DayEventLayout.segmentFor(it, date, zone) })
    }

    BoxWithConstraints(
        modifier = modifier
            .height(HOUR_HEIGHT * 24)
            .drawBehind {
                val h = HOUR_HEIGHT.toPx()
                for (i in 0..24) {
                    drawLine(lineColor, Offset(0f, i * h), Offset(size.width, i * h), strokeWidth = 1f)
                }
                drawLine(lineColor, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1f)
            },
    ) {
        val columnWidth = maxWidth
        positioned.forEach { p ->
            val event = byId[p.segment.eventId] ?: return@forEach
            val top = HOUR_HEIGHT * (p.segment.startMinute / 60f)
            val minutes = maxOf(p.segment.endMinute - p.segment.startMinute, DayEventLayout.MIN_VISUAL_MINUTES)
            val clamped = minOf(minutes, MINUTES_PER_DAY - p.segment.startMinute)
            val height = (HOUR_HEIGHT * (clamped / 60f)) - 1.dp
            val laneWidth = columnWidth / p.columnCount
            EventBlock(
                event = event,
                zone = zone,
                locale = locale,
                showTime = !compact && height >= 44.dp,
                onClick = { onEventClick(event) },
                modifier = Modifier
                    .offset(x = laneWidth * p.column, y = top)
                    .width(laneWidth - 1.dp)
                    .height(height),
            )
        }
    }
}

@Composable
private fun EventBlock(
    event: Event,
    zone: ZoneId,
    locale: Locale,
    showTime: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = eventColor(event)
    val fg = contentColorFor(bg)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Text(
            text = event.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = if (showTime) 1 else 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (showTime) {
            Text(
                text = eventTimeLabel(event, zone, locale),
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
