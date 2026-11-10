package com.patronhubdevs.calendar.feature.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.calendar.DateRange
import com.patronhubdevs.calendar.domain.events.Event
import com.patronhubdevs.calendar.domain.events.EventDayMapper
import com.patronhubdevs.calendar.domain.events.ObserveEventsInRangeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class AgendaSection(val date: LocalDate, val events: List<Event>)

data class AgendaUiState(
    val today: LocalDate,
    val zone: ZoneId,
    val sections: List<AgendaSection>,
    val isLoading: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AgendaViewModel @Inject constructor(
    private val observeEvents: ObserveEventsInRangeUseCase,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val todayFlow = MutableStateFlow(timeProvider.today())
    private val horizonDays = MutableStateFlow(INITIAL_HORIZON_DAYS)

    val uiState: StateFlow<AgendaUiState> = combine(todayFlow, horizonDays) { today, days -> today to days }
        .flatMapLatest { (today, days) ->
            val zone = timeProvider.zone()
            val range = DateRange(today, today.plusDays(days.toLong() - 1))
            observeEvents(range, zone).map { events ->
                val byDate = EventDayMapper.groupByDate(events, range, zone)
                AgendaUiState(
                    today = today,
                    zone = zone,
                    sections = byDate.toSortedMap().map { (date, list) -> AgendaSection(date, list) },
                    isLoading = false,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AgendaUiState(todayFlow.value, timeProvider.zone(), emptyList(), isLoading = true),
        )

    fun refreshToday() {
        todayFlow.value = timeProvider.today()
    }

    fun loadMore() = horizonDays.update { it + HORIZON_STEP_DAYS }

    private companion object {
        const val INITIAL_HORIZON_DAYS = 60
        const val HORIZON_STEP_DAYS = 60
    }
}
