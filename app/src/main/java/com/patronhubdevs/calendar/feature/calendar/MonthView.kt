package com.patronhubdevs.calendar.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.core.designsystem.contentColorFor
import com.patronhubdevs.calendar.domain.calendar.CalendarBounds
import com.patronhubdevs.calendar.domain.calendar.CalendarDay
import com.patronhubdevs.calendar.domain.calendar.MonthGrid
import com.patronhubdevs.calendar.domain.calendar.MonthGridGenerator
import com.patronhubdevs.calendar.domain.calendar.WeekCalculator
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayClassifier
import com.patronhubdevs.calendar.domain.holidays.nameFor
import com.patronhubdevs.calendar.feature.holidays.HolidayBars
import com.patronhubdevs.calendar.feature.holidays.HolidayChip
import com.patronhubdevs.calendar.feature.common.DateFormatters
import com.patronhubdevs.calendar.feature.common.eventColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

private const val MAX_DOTS = 3

/**
 * Swipeable month grid. Pager page index maps 1:1 to a month via [CalendarBounds].
 *
 * @param cellHeight fixed row height, or null to divide the available height evenly (wide layout).
 * @param showChips draw titled chips instead of dots when cells are tall enough.
 */
@Composable
fun MonthPager(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    eventsByDate: Map<LocalDate, List<Event>>,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleMonthChanged: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    holidaysByDate: Map<LocalDate, List<Holiday>> = emptyMap(),
    cellHeight: Dp? = 52.dp,
    showChips: Boolean = false,
) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    val pagerState = rememberPagerState(
        initialPage = CalendarBounds.monthToPage(visibleMonth),
        pageCount = { CalendarBounds.PAGE_COUNT },
    )

    // Pager -> state: report the page the user settled on.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            onVisibleMonthChanged(CalendarBounds.pageToMonth(page))
        }
    }
    // State -> pager: follow external changes (Today, previous/next buttons, tapping an adjacent-month day).
    LaunchedEffect(visibleMonth) {
        val target = CalendarBounds.monthToPage(visibleMonth)
        if (pagerState.currentPage != target) pagerState.animateScrollToPage(target)
    }

    Column(modifier) {
        WeekdayHeader(firstDayOfWeek, locale)
        HorizontalPager(
            state = pagerState,
            modifier = if (cellHeight != null) Modifier.fillMaxWidth().height(cellHeight * 6) else Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
            key = { it },
        ) { page ->
            val month = CalendarBounds.pageToMonth(page)
            val grid = remember(month, today, firstDayOfWeek) {
                MonthGridGenerator.generate(month, today, firstDayOfWeek, fixedSixWeeks = true)
            }
            MonthPage(
                grid = grid,
                selectedDate = selectedDate,
                eventsByDate = eventsByDate,
                holidaysByDate = holidaysByDate,
                cellHeight = cellHeight,
                showChips = showChips,
                onDateSelected = onDateSelected,
            )
        }
    }
}

@Composable
private fun WeekdayHeader(firstDayOfWeek: DayOfWeek, locale: Locale) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        WeekCalculator.orderedDays(firstDayOfWeek).forEach { day ->
            Text(
                text = DateFormatters.weekdayShort(day, locale),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MonthPage(
    grid: MonthGrid,
    selectedDate: LocalDate,
    eventsByDate: Map<LocalDate, List<Event>>,
    holidaysByDate: Map<LocalDate, List<Holiday>>,
    cellHeight: Dp?,
    showChips: Boolean,
    onDateSelected: (LocalDate) -> Unit,
) {
    Column(if (cellHeight != null) Modifier.fillMaxWidth() else Modifier.fillMaxSize()) {
        grid.weeks.forEach { week ->
            Row(
                if (cellHeight != null) Modifier.fillMaxWidth().height(cellHeight)
                else Modifier.fillMaxWidth().weight(1f),
            ) {
                week.forEach { day ->
                    DayCell(
                        day = day,
                        isSelected = day.date == selectedDate,
                        events = eventsByDate[day.date].orEmpty(),
                        holidays = holidaysByDate[day.date].orEmpty(),
                        showChips = showChips,
                        onClick = { onDateSelected(day.date) },
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: CalendarDay,
    isSelected: Boolean,
    events: List<Event>,
    holidays: List<Holiday>,
    showChips: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val language = Locale.getDefault().language
    val locale = Locale.getDefault()
    val label = DateFormatters.fullDate(day.date, locale)
    val selectedText = stringResource(R.string.cd_selected_day, label)
    val todayText = stringResource(R.string.cd_today, label)
    val eventsText = stringResource(R.string.cd_day_with_events, label, events.size)
    val base = when {
        isSelected -> selectedText
        day.isToday -> todayText
        events.isNotEmpty() -> eventsText
        else -> label
    }
    // Colour is never the only cue: holiday names (and 'working day' for special working days) are announced.
    val description = if (holidays.isEmpty()) base else base + ". " + holidays.joinToString(", ") {
        it.nameFor(language) + if (HolidayClassifier.isNonWorking(it)) "" else " (working day)"
    }
    val dayOff = holidays.any(HolidayClassifier::isNonWorking)

    Column(
        modifier = modifier
            .padding(1.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) colors.primaryContainer.copy(alpha = 0.55f) else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val numberColor = when {
            day.isToday -> colors.onPrimary
            dayOff && day.isInCurrentMonth -> colors.error
            day.isInCurrentMonth -> colors.onSurface
            else -> colors.onSurfaceVariant.copy(alpha = 0.5f)
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (day.isToday) colors.primary else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = DateFormatters.dayOfMonth(day.date),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = numberColor,
            )
        }
        if (holidays.isNotEmpty()) {
            if (showChips) HolidayChip(holidays.first(), language, Modifier.padding(top = 2.dp)) else HolidayBars(holidays)
        }
        if (events.isNotEmpty()) {
            if (showChips) EventChips(events) else EventDots(events)
        }
    }
}

@Composable
private fun EventDots(events: List<Event>) {
    Row(
        modifier = Modifier.padding(top = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        events.take(MAX_DOTS).forEach { event ->
            Box(Modifier.size(5.dp).clip(CircleShape).background(eventColor(event)))
        }
    }
}

@Composable
private fun EventChips(events: List<Event>) {
    Column(Modifier.padding(top = 2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        events.take(2).forEach { event ->
            val bg = eventColor(event)
            Text(
                text = event.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(bg)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                style = MaterialTheme.typography.labelSmall,
                color = contentColorFor(bg),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (events.size > 2) {
            Text(
                text = stringResource(R.string.more_events, events.size - 2),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
