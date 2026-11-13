package com.patronhubdevs.calendar.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.calendar.CalendarBounds
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.calendar.MonthGridGenerator
import com.patronhubdevs.calendar.domain.calendar.WeekCalculator
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventDayMapper
import com.patronhubdevs.calendar.domain.events.ObserveEventsInRangeUseCase
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayDayMapper
import com.patronhubdevs.calendar.domain.holidays.HolidayDisplayCategory
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

enum class CalendarMode { MONTH, WEEK, DAY }

data class CalendarUiState(
    val mode: CalendarMode,
    val selectedDate: LocalDate,
    val visibleMonth: YearMonth,
    val today: LocalDate,
    val firstDayOfWeek: DayOfWeek,
    val zone: ZoneId,
    val eventsByDate: Map<LocalDate, List<Event>>,
    /** Official holidays, kept apart from personal events. Already filtered by [visibleHolidayCategories]. */
    val holidaysByDate: Map<LocalDate, List<Holiday>>,
    val visibleHolidayCategories: Set<HolidayDisplayCategory>,
    val hasHolidayData: Boolean,
    val isLoading: Boolean,
) {
    val selectedDayHolidays: List<Holiday> get() = holidaysByDate[selectedDate].orEmpty()
    val selectedDayEvents: List<Event> get() = eventsByDate[selectedDate].orEmpty()
    val weekDates: List<LocalDate> get() = WeekCalculator.datesOfWeek(selectedDate, firstDayOfWeek)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val observeEvents: ObserveEventsInRangeUseCase,
    private val holidayRepository: HolidayRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private data class Selection(
        val mode: CalendarMode,
        val selectedDate: LocalDate,
        val visibleMonth: YearMonth,
    )

    // Phase 1-2 default. A user-facing preference arrives with the settings phase.
    private val firstDayOfWeek = DayOfWeek.SUNDAY

    private val todayFlow = MutableStateFlow(timeProvider.today())
    private val selection = MutableStateFlow(
        Selection(CalendarMode.MONTH, todayFlow.value, YearMonth.from(todayFlow.value)),
    )

    /** Events for the window the current mode needs. Re-queries only when that window changes. */
    private val eventsByDate: Flow<Map<LocalDate, List<Event>>> = selection
        .map(::rangeFor)
        .distinctUntilChanged()
        .flatMapLatest { range ->
            val zone = timeProvider.zone()
            observeEvents(range, zone).map { EventDayMapper.groupByDate(it, range, zone) }
        }

    private val holidayCategories = MutableStateFlow(HolidayDayMapper.ALL_CATEGORIES)

    val uiState: StateFlow<CalendarUiState> = combine(
        selection, todayFlow, eventsByDate, holidayRepository.observeHolidays(), holidayCategories,
    ) { sel, today, events, holidays, categories ->
        CalendarUiState(
            mode = sel.mode,
            selectedDate = sel.selectedDate,
            visibleMonth = sel.visibleMonth,
            today = today,
            firstDayOfWeek = firstDayOfWeek,
            zone = timeProvider.zone(),
            eventsByDate = events,
            holidaysByDate = HolidayDayMapper.byDate(holidays, rangeFor(sel), categories),
            visibleHolidayCategories = categories,
            hasHolidayData = holidays.isNotEmpty(),
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(
            mode = selection.value.mode,
            selectedDate = selection.value.selectedDate,
            visibleMonth = selection.value.visibleMonth,
            today = todayFlow.value,
            firstDayOfWeek = firstDayOfWeek,
            zone = timeProvider.zone(),
            eventsByDate = emptyMap(),
            holidaysByDate = emptyMap(),
            visibleHolidayCategories = HolidayDayMapper.ALL_CATEGORIES,
            hasHolidayData = false,
            isLoading = true,
        ),
    )

    private fun rangeFor(sel: Selection): DateRange = when (sel.mode) {
        CalendarMode.MONTH -> MonthGridGenerator.rangeWithNeighbours(sel.visibleMonth, firstDayOfWeek)
        CalendarMode.WEEK -> WeekCalculator.weekRange(sel.selectedDate, firstDayOfWeek)
        CalendarMode.DAY -> DateRange(sel.selectedDate, sel.selectedDate)
    }

    fun refreshToday() {
        todayFlow.value = timeProvider.today()
    }

    fun onModeChanged(mode: CalendarMode) = selection.update { it.copy(mode = mode) }

    /** A date was tapped (or moved to by week/day navigation). The visible month follows it. */
    fun onDateSelected(date: LocalDate) {
        val d = CalendarBounds.coerce(date)
        selection.update { it.copy(selectedDate = d, visibleMonth = YearMonth.from(d)) }
    }

    /** The month pager settled on [month]. Keeps the selection inside the visible month. */
    fun onVisibleMonthChanged(month: YearMonth) {
        val m = CalendarBounds.coerce(month)
        selection.update { sel ->
            if (sel.visibleMonth == m) return@update sel
            val today = todayFlow.value
            val newSelected = when {
                YearMonth.from(sel.selectedDate) == m -> sel.selectedDate
                YearMonth.from(today) == m -> today
                else -> m.atDay(1)
            }
            sel.copy(visibleMonth = m, selectedDate = newSelected)
        }
    }

    fun onHolidayCategoryToggled(category: HolidayDisplayCategory) = holidayCategories.update {
        if (category in it) it - category else it + category
    }

    fun onPrevious() = step(-1)
    fun onNext() = step(1)

    private fun step(direction: Int) {
        val sel = selection.value
        when (sel.mode) {
            CalendarMode.MONTH -> onVisibleMonthChanged(sel.visibleMonth.plusMonths(direction.toLong()))
            CalendarMode.WEEK -> onDateSelected(sel.selectedDate.plusWeeks(direction.toLong()))
            CalendarMode.DAY -> onDateSelected(sel.selectedDate.plusDays(direction.toLong()))
        }
    }

    fun onToday() = onDateSelected(timeProvider.today().also { todayFlow.value = it })
}
