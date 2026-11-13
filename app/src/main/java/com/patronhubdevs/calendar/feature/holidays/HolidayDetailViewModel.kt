package com.patronhubdevs.calendar.feature.holidays

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayChange
import com.patronhubdevs.calendar.domain.holidays.HolidayDatasetInfo
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository
import com.patronhubdevs.calendar.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HolidayDetailUiState(
    val isLoading: Boolean,
    val holiday: Holiday?,
    val history: List<HolidayChange>,
    val datasetInfo: HolidayDatasetInfo?,
)

@HiltViewModel
class HolidayDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: HolidayRepository,
) : ViewModel() {
    private val id: String = savedStateHandle[Routes.ARG_HOLIDAY_ID] ?: ""

    val uiState: StateFlow<HolidayDetailUiState> = combine(
        repository.observeHoliday(id), repository.observeHistory(id), repository.observeDatasetInfo(),
    ) { holiday, history, info -> HolidayDetailUiState(false, holiday, history, info) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HolidayDetailUiState(true, null, emptyList(), null))
}
