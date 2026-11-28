package com.patronhubdevs.calendar.feature.calendar

import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.domain.calendar.WeekCalculator
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayDisplayCategory
import com.patronhubdevs.calendar.feature.holidays.HolidayFilterRow
import com.patronhubdevs.calendar.feature.holidays.HolidayListItem
import com.patronhubdevs.calendar.feature.common.DateFormatters
import com.patronhubdevs.calendar.feature.common.EventListItem
import com.patronhubdevs.calendar.navigation.AppOverflowMenu
import com.patronhubdevs.calendar.navigation.MainScaffold
import com.patronhubdevs.calendar.navigation.TopLevelDestination
import java.time.LocalDate
import java.util.Locale

private val WIDE_BREAKPOINT = 720.dp

@Composable
fun CalendarRoute(
    currentRoute: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenEvent: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHoliday: (String) -> Unit,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshToday() }

    CalendarScreen(
        state = state,
        currentRoute = currentRoute,
        onNavigateTopLevel = onNavigateTopLevel,
        onModeChanged = viewModel::onModeChanged,
        onDateSelected = viewModel::onDateSelected,
        onVisibleMonthChanged = viewModel::onVisibleMonthChanged,
        onPrevious = viewModel::onPrevious,
        onNext = viewModel::onNext,
        onToday = viewModel::onToday,
        onAddEvent = onAddEvent,
        onOpenEvent = onOpenEvent,
        onOpenSettings = onOpenSettings,
        onOpenHoliday = onOpenHoliday,
        onHolidayCategoryToggled = viewModel::onHolidayCategoryToggled,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    currentRoute: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onModeChanged: (CalendarMode) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleMonthChanged: (java.time.YearMonth) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenEvent: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHoliday: (String) -> Unit,
    onHolidayCategoryToggled: (HolidayDisplayCategory) -> Unit,
) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    val title = when (state.mode) {
        CalendarMode.MONTH -> DateFormatters.monthTitle(state.visibleMonth, locale)
        CalendarMode.WEEK -> DateFormatters.weekRangeTitle(
            WeekCalculator.weekRange(state.selectedDate, state.firstDayOfWeek), locale,
        )
        CalendarMode.DAY -> DateFormatters.mediumDate(state.selectedDate, locale)
    }

    MainScaffold(
        currentRoute = currentRoute,
        onNavigateTopLevel = onNavigateTopLevel,
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                actions = {
                    TextButton(onClick = onToday) { Text(stringResource(R.string.today)) }
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.previous))
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.next))
                    }
                    AppOverflowMenu(onOpenSettings)
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddEvent(state.selectedDate) }) {
                Icon(Icons.Filled.Add, stringResource(R.string.add_event))
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ModeSelector(state.mode, onModeChanged)
            if (state.hasHolidayData) HolidayFilterRow(state.visibleHolidayCategories, onHolidayCategoryToggled)
            when (state.mode) {
                CalendarMode.MONTH -> MonthContent(state, onDateSelected, onVisibleMonthChanged, onOpenEvent, onOpenHoliday, locale)
                CalendarMode.WEEK -> TimeGridView(
                    days = state.weekDates,
                    eventsByDate = state.eventsByDate,
                    today = state.today,
                    selectedDate = state.selectedDate,
                    zone = state.zone,
                    onDayClick = { date ->
                        onDateSelected(date)
                        onModeChanged(CalendarMode.DAY)
                    },
                    onEventClick = { onOpenEvent(it.id) },
                    modifier = Modifier.fillMaxSize(),
                    holidaysByDate = state.holidaysByDate,
                )
                CalendarMode.DAY -> TimeGridView(
                    days = listOf(state.selectedDate),
                    eventsByDate = state.eventsByDate,
                    today = state.today,
                    selectedDate = state.selectedDate,
                    zone = state.zone,
                    onDayClick = {},
                    onEventClick = { onOpenEvent(it.id) },
                    modifier = Modifier.fillMaxSize(),
                    holidaysByDate = state.holidaysByDate,
                )
            }
        }
    }
}

@Composable
private fun ModeSelector(selected: CalendarMode, onSelected: (CalendarMode) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CalendarMode.entries.forEach { mode ->
            FilterChip(
                selected = mode == selected,
                onClick = { onSelected(mode) },
                label = {
                    Text(
                        stringResource(
                            when (mode) {
                                CalendarMode.MONTH -> R.string.mode_month
                                CalendarMode.WEEK -> R.string.mode_week
                                CalendarMode.DAY -> R.string.mode_day
                            },
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun MonthContent(
    state: CalendarUiState,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleMonthChanged: (java.time.YearMonth) -> Unit,
    onOpenEvent: (String) -> Unit,
    onOpenHoliday: (String) -> Unit,
    locale: Locale,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= WIDE_BREAKPOINT
        if (wide) {
            // Tablet / landscape: grid with titled chips on the left, selected day on the right.
            Row(Modifier.fillMaxSize()) {
                MonthPager(
                    visibleMonth = state.visibleMonth,
                    selectedDate = state.selectedDate,
                    today = state.today,
                    firstDayOfWeek = state.firstDayOfWeek,
                    eventsByDate = state.eventsByDate,
                    onDateSelected = onDateSelected,
                    onVisibleMonthChanged = onVisibleMonthChanged,
                    modifier = Modifier.weight(1.6f).fillMaxSize().padding(horizontal = 8.dp),
                    holidaysByDate = state.holidaysByDate,
                    cellHeight = null,
                    showChips = true,
                )
                VerticalDivider()
                SelectedDayPanel(state, onOpenEvent, onOpenHoliday, locale, Modifier.weight(1f).fillMaxSize())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                MonthPager(
                    visibleMonth = state.visibleMonth,
                    selectedDate = state.selectedDate,
                    today = state.today,
                    firstDayOfWeek = state.firstDayOfWeek,
                    eventsByDate = state.eventsByDate,
                    onDateSelected = onDateSelected,
                    onVisibleMonthChanged = onVisibleMonthChanged,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    holidaysByDate = state.holidaysByDate,
                )
                HorizontalDivider(Modifier.padding(top = 4.dp))
                SelectedDayPanel(state, onOpenEvent, onOpenHoliday, locale, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SelectedDayPanel(
    state: CalendarUiState,
    onOpenEvent: (String) -> Unit,
    onOpenHoliday: (String) -> Unit,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = DateFormatters.fullDate(state.selectedDate, locale),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        DayEventsList(state.selectedDayHolidays, state.selectedDayEvents, state.zone, locale, onOpenEvent, onOpenHoliday)
    }
}

@Composable
private fun DayEventsList(
    holidays: List<Holiday>,
    events: List<Event>,
    zone: java.time.ZoneId,
    locale: Locale,
    onOpenEvent: (String) -> Unit,
    onOpenHoliday: (String) -> Unit,
) {
    if (events.isEmpty() && holidays.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopCenter) {
            Text(
                text = stringResource(R.string.no_events_day),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Official holidays first, visually and structurally separate from the user's own events.
        items(holidays, key = { "holiday-" + it.id }) { h ->
            HolidayListItem(h, locale.language, onClick = { onOpenHoliday(h.id) })
        }
        items(events, key = { it.id }) { event ->
            EventListItem(event, zone, locale, onClick = { onOpenEvent(event.id) })
        }
    }
}
