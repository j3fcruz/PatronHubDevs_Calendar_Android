package com.patronhubdevs.calendar.feature.holidays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayDisplayCategory
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.patronhubdevs.calendar.domain.holidays.HolidayDatasetInfo
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus
import com.patronhubdevs.calendar.domain.holidays.nameFor
import com.patronhubdevs.calendar.feature.common.DateFormatters
import com.patronhubdevs.calendar.navigation.AppOverflowMenu
import com.patronhubdevs.calendar.navigation.MainScaffold
import com.patronhubdevs.calendar.navigation.TopLevelDestination
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun HolidaysRoute(
    currentRoute: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onOpenHoliday: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HolidaysViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HolidaysScreen(
        state, currentRoute, onNavigateTopLevel, onOpenHoliday, onOpenSettings,
        viewModel::onYearSelected, viewModel::onCategoryToggled, viewModel::onAreaSelected, viewModel::onRefresh,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidaysScreen(
    state: HolidaysUiState,
    currentRoute: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onOpenHoliday: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onYearSelected: (Int) -> Unit,
    onCategoryToggled: (HolidayDisplayCategory) -> Unit,
    onAreaSelected: (String?) -> Unit,
    onRefresh: () -> Unit,
) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    MainScaffold(
        currentRoute = currentRoute,
        onNavigateTopLevel = onNavigateTopLevel,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.holidays_title)) },
                actions = {
                    if (state.syncConfigured) {
                        IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, stringResource(R.string.holidays_refresh)) }
                    }
                    AppOverflowMenu(onOpenSettings)
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                !state.hasData -> Column(
                    Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.holidays_empty_title), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.holidays_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { DatasetCard(state.datasetInfo, state.syncConfigured, locale) }
                    item { FilterRows(state, onYearSelected, onCategoryToggled, onAreaSelected) }
                    if (state.holidays.isEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.holidays_none_for_filter),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                        }
                    }
                    items(state.holidays, key = { it.id }) { HolidayRow(it, locale) { onOpenHoliday(it.id) } }
                }
            }
        }
    }
}

@Composable
private fun DatasetCard(info: HolidayDatasetInfo?, syncConfigured: Boolean, locale: Locale) {
    if (info == null) return
    val dev = info.channel == "dev"
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (dev) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(stringResource(R.string.dataset_info, info.version), style = MaterialTheme.typography.labelLarge)
            Text(
                stringResource(if (dev) R.string.dataset_channel_dev else R.string.dataset_channel_production),
                style = MaterialTheme.typography.bodySmall,
            )
            info.importedAt?.let {
                val shown = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).format(it.atZone(ZoneId.systemDefault()))
                Text(stringResource(R.string.dataset_imported, shown), style = MaterialTheme.typography.bodySmall)
            }
            if (!syncConfigured) {
                Text(stringResource(R.string.holidays_sync_not_configured), style = MaterialTheme.typography.bodySmall)
            } else {
                info.lastCheckedAt?.let {
                    val shown = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale).format(it.atZone(ZoneId.systemDefault()))
                    Text(stringResource(R.string.holidays_last_checked, shown), style = MaterialTheme.typography.bodySmall)
                }
                // Offline or a refused download never removes data: say so instead of showing an error state.
                if (info.lastError != null) {
                    Text(stringResource(R.string.holidays_sync_failed), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun FilterRows(
    state: HolidaysUiState,
    onYearSelected: (Int) -> Unit,
    onCategoryToggled: (HolidayDisplayCategory) -> Unit,
    onAreaSelected: (String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.years) { y ->
                FilterChip(selected = y == state.selectedYear, onClick = { onYearSelected(y) }, label = { Text(y.toString()) })
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(HolidayDisplayCategory.entries.toList()) { c ->
                FilterChip(selected = c in state.categories, onClick = { onCategoryToggled(c) },
                    label = { Text(c.label()) })
            }
        }
        if (state.regionalAreas.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(state.selectedArea == null, { onAreaSelected(null) }, { Text(stringResource(R.string.filter_all_areas)) }) }
                item { FilterChip(state.selectedArea == NATIONAL_ONLY, { onAreaSelected(NATIONAL_ONLY) }, { Text(stringResource(R.string.filter_national)) }) }
                items(state.regionalAreas) { a -> FilterChip(state.selectedArea == a.id, { onAreaSelected(a.id) }, { Text(a.name) }) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HolidayRow(h: Holiday, locale: Locale, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(DateFormatters.weekdayShort(h.date.dayOfWeek, locale), style = MaterialTheme.typography.labelSmall)
                Text(h.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge)
                Text(h.date.month.getDisplayName(java.time.format.TextStyle.SHORT, locale), style = MaterialTheme.typography.labelSmall)
            }
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(h.nameFor(locale.language), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(h.category.labelRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (h.status != VerificationStatus.OFFICIAL) {
                    Text(
                        stringResource(h.status.labelRes()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
