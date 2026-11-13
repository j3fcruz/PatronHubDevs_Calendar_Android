package com.patronhubdevs.calendar.feature.holidays

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayArea
import com.patronhubdevs.calendar.data.holidays.HolidaySyncService
import com.patronhubdevs.calendar.domain.holidays.HolidayDisplayCategory
import com.patronhubdevs.calendar.work.HolidaySyncScheduler
import com.patronhubdevs.calendar.domain.holidays.HolidayDatasetInfo
import com.patronhubdevs.calendar.domain.holidays.HolidayFilter
import com.patronhubdevs.calendar.domain.holidays.HolidayFilters
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class HolidaysUiState(
    val isLoading: Boolean,
    val hasData: Boolean,
    val years: List<Int>,
    val selectedYear: Int?,
    val categories: Set<HolidayDisplayCategory>,
    val syncConfigured: Boolean,
    val regionalAreas: List<HolidayArea>,
    /** null = all areas; [NATIONAL_ONLY] = nationwide only; otherwise an area id. */
    val selectedArea: String?,
    val holidays: List<Holiday>,
    val datasetInfo: HolidayDatasetInfo?,
)

private data class Selection(val year: Int?, val categories: Set<HolidayDisplayCategory>, val area: String?)

const val NATIONAL_ONLY = "__national__"

@HiltViewModel
class HolidaysViewModel @Inject constructor(
    repository: HolidayRepository,
    timeProvider: TimeProvider,
    private val scheduler: HolidaySyncScheduler,
    private val syncService: HolidaySyncService,
) : ViewModel() {

    private val selection = MutableStateFlow(Selection(null, emptySet(), null))

    val uiState: StateFlow<HolidaysUiState> = combine(
        repository.observeHolidays(), repository.observeDatasetInfo(), repository.observeAreas(), selection,
    ) { all, info, areas, sel ->
        val years = HolidayFilters.years(all)
        val today = timeProvider.today().year
        // Default to the current year when covered, otherwise the nearest covered year.
        val year = sel.year?.takeIf { it in years } ?: years.minByOrNull { kotlin.math.abs(it - today) }
        val filter = HolidayFilter(
            year = year, displayCategories = sel.categories,
            areaId = sel.area?.takeIf { it != NATIONAL_ONLY }, nationalOnly = sel.area == NATIONAL_ONLY,
        )
        HolidaysUiState(
            isLoading = false, hasData = all.isNotEmpty(), years = years, selectedYear = year,
            categories = sel.categories, syncConfigured = syncService.isConfigured,
            regionalAreas = if (HolidayFilters.hasRegional(all)) areas.filter { it.scope != GeographicScope.NATIONAL } else emptyList(),
            selectedArea = sel.area, holidays = HolidayFilters.apply(all, filter), datasetInfo = info,
        )
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        HolidaysUiState(true, false, emptyList(), null, emptySet(), false, emptyList(), null, emptyList(), null),
    )

    fun onYearSelected(year: Int) = selection.update { it.copy(year = year) }

    /** Manual refresh: enqueue one unique sync (no-op when no endpoint is configured). */
    fun onRefresh() = scheduler.syncNow()

    fun onCategoryToggled(category: HolidayDisplayCategory) = selection.update {
        it.copy(categories = if (category in it.categories) it.categories - category else it.categories + category)
    }

    fun onAreaSelected(area: String?) = selection.update { it.copy(area = area) }
}
