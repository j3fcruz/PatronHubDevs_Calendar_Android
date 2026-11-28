package com.patronhubdevs.calendar.feature.holidays

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.domain.holidays.GeographicScope
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.nameFor
import com.patronhubdevs.calendar.feature.common.DateFormatters
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun HolidayDetailRoute(onBack: () -> Unit, viewModel: HolidayDetailViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HolidayDetailScreen(state, onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayDetailScreen(state: HolidayDetailUiState, onBack: () -> Unit) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val noBrowser = stringResource(R.string.about_no_browser)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.holiday_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
                },
            )
        },
    ) { padding ->
        val h = state.holiday
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (h == null) {
                if (!state.isLoading) Text(stringResource(R.string.detail_not_found))
                return@Column
            }
            Text(h.nameFor(locale.language), style = MaterialTheme.typography.headlineSmall)
            if (h.nameFor(locale.language) != h.name) Text(h.name, style = MaterialTheme.typography.titleMedium)

            Field(stringResource(R.string.detail_date), DateFormatters.fullDate(h.date, locale))
            Field(stringResource(R.string.detail_classification), stringResource(h.category.labelRes()))
            Field(stringResource(R.string.detail_coverage), coverage(h))
            if (h.statutoryBasis != null) {
                Field(stringResource(R.string.detail_legal_basis), h.statutoryBasis)
            } else {
                Field(stringResource(R.string.detail_proclamation), stringResource(R.string.detail_proclamation_value, h.proclamationNumber))
            }
            Field(stringResource(R.string.detail_verification), stringResource(h.status.labelRes()))
            HorizontalDivider()

            Text(stringResource(R.string.detail_source), style = MaterialTheme.typography.titleMedium)
            val s = h.source
            if (s == null) {
                Text(
                    stringResource(if (h.statutoryBasis != null) R.string.detail_statutory_note else R.string.detail_no_source),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(s.title ?: s.documentId.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.detail_issued_by, s.issuingAuthority), style = MaterialTheme.typography.bodyMedium)
                s.signedDate?.let { Text(stringResource(R.string.detail_signed, DateFormatters.mediumDate(it, locale)), style = MaterialTheme.typography.bodyMedium) }
                s.sha256?.let {
                    Text(stringResource(R.string.detail_source_hash, it), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (s.url.isSafeHttpsUrl()) {
                    OutlinedButton(
                        onClick = {
                            try { uriHandler.openUri(s.url!!) } catch (e: Exception) { Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.detail_open_source)) }
                }
            }

            if (state.history.isNotEmpty()) {
                HorizontalDivider()
                Text(stringResource(R.string.detail_history), style = MaterialTheme.typography.titleMedium)
                state.history.forEach { c ->
                    val shown = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).format(c.changedAt.atZone(ZoneId.systemDefault()))
                    Text("${c.type} · $shown", style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.detail_history_entry, c.type, c.datasetVersion), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            state.datasetInfo?.let {
                Text(stringResource(R.string.dataset_info, it.version), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun coverage(h: Holiday): String =
    if (h.scope == GeographicScope.NATIONAL) stringResource(R.string.scope_national)
    else stringResource(h.scope.labelRes()) + ": " + h.areaNames.joinToString(", ")

@Composable
private fun Field(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
