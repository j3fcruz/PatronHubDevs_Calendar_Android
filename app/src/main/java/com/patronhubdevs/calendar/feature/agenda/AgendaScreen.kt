package com.patronhubdevs.calendar.feature.agenda

import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.feature.common.DateFormatters
import com.patronhubdevs.calendar.feature.common.EventListItem
import com.patronhubdevs.calendar.navigation.AppOverflowMenu
import com.patronhubdevs.calendar.navigation.MainScaffold
import com.patronhubdevs.calendar.navigation.TopLevelDestination
import java.time.LocalDate
import java.util.Locale

@Composable
fun AgendaRoute(
    currentRoute: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenEvent: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: AgendaViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshToday() }
    AgendaScreen(state, currentRoute, onNavigateTopLevel, viewModel::loadMore, onAddEvent, onOpenEvent, onOpenSettings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(
    state: AgendaUiState,
    currentRoute: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onLoadMore: () -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenEvent: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    MainScaffold(
        currentRoute = currentRoute,
        onNavigateTopLevel = onNavigateTopLevel,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_agenda)) },
                actions = { AppOverflowMenu(onOpenSettings) },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddEvent(state.today) }) {
                Icon(Icons.Filled.Add, stringResource(R.string.add_event))
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.sections.isEmpty() -> EmptyAgenda(onLoadMore, Modifier.align(Alignment.Center))
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.sections.forEach { section ->
                        item(key = "header-${section.date}") {
                            Text(
                                text = dateHeader(section.date, state.today, locale),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                            )
                        }
                        items(section.events, key = { "${section.date}-${it.id}" }) { event ->
                            EventListItem(event, state.zone, locale, onClick = { onOpenEvent(event.id) })
                        }
                    }
                    item(key = "load-more") {
                        TextButton(onClick = onLoadMore, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.load_more))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAgenda(onLoadMore: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.agenda_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.agenda_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        TextButton(onClick = onLoadMore, modifier = Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.load_more))
        }
    }
}

@Composable
private fun dateHeader(date: LocalDate, today: LocalDate, locale: Locale): String {
    val label = DateFormatters.fullDate(date, locale)
    return if (date == today) "${stringResource(R.string.today)} · $label" else label
}
