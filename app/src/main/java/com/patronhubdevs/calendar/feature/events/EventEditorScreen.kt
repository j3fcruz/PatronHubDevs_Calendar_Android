package com.patronhubdevs.calendar.feature.events

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.core.designsystem.EventPalette
import com.patronhubdevs.calendar.domain.events.EventError
import com.patronhubdevs.calendar.domain.events.EventValidator
import com.patronhubdevs.calendar.feature.common.DateFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.Locale

@Composable
fun EventEditorRoute(
    onFinished: () -> Unit,
    viewModel: EventEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onFinished() }
    EventEditorScreen(
        state = state,
        onClose = onFinished,
        onTitleChanged = viewModel::onTitleChanged,
        onDescriptionChanged = viewModel::onDescriptionChanged,
        onLocationChanged = viewModel::onLocationChanged,
        onColorChanged = viewModel::onColorChanged,
        onAllDayChanged = viewModel::onAllDayChanged,
        onStartDateChanged = viewModel::onStartDateChanged,
        onStartTimeChanged = viewModel::onStartTimeChanged,
        onEndDateChanged = viewModel::onEndDateChanged,
        onEndTimeChanged = viewModel::onEndTimeChanged,
        onSave = viewModel::onSave,
        onDelete = viewModel::onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorScreen(
    state: EventEditorUiState,
    onClose: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onLocationChanged: (String) -> Unit,
    onColorChanged: (Int?) -> Unit,
    onAllDayChanged: (Boolean) -> Unit,
    onStartDateChanged: (LocalDate) -> Unit,
    onStartTimeChanged: (LocalTime) -> Unit,
    onEndDateChanged: (LocalDate) -> Unit,
    onEndTimeChanged: (LocalTime) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val locale = remember(LocalConfiguration.current) { Locale.getDefault() }
    val draft = state.draft
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isEditing) R.string.edit_event else R.string.new_event)) },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.Filled.Close, stringResource(R.string.close)) }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, stringResource(R.string.delete))
                        }
                    }
                    TextButton(onClick = onSave, enabled = !state.isSaving && !state.isLoading) {
                        Text(stringResource(R.string.save))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = draft.title,
                onValueChange = onTitleChanged,
                label = { Text(stringResource(R.string.field_title)) },
                isError = state.errors.any { it == EventError.TITLE_BLANK || it == EventError.TITLE_TOO_LONG },
                supportingText = {
                    errorText(state.errors, EventError.TITLE_BLANK, EventError.TITLE_TOO_LONG)?.let { Text(it) }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.field_all_day), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = draft.isAllDay, onCheckedChange = onAllDayChanged)
            }

            DateTimeRow(
                label = stringResource(R.string.field_starts),
                date = draft.startDate,
                time = draft.startTime,
                showTime = !draft.isAllDay,
                locale = locale,
                onDate = onStartDateChanged,
                onTime = onStartTimeChanged,
            )
            DateTimeRow(
                label = stringResource(R.string.field_ends),
                date = draft.endDate,
                time = draft.endTime,
                showTime = !draft.isAllDay,
                locale = locale,
                onDate = onEndDateChanged,
                onTime = onEndTimeChanged,
            )
            errorText(state.errors, EventError.END_BEFORE_START)?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (!draft.isAllDay) {
                Text(
                    stringResource(R.string.field_timezone, draft.zone.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = draft.location,
                onValueChange = onLocationChanged,
                label = { Text(stringResource(R.string.field_location)) },
                isError = EventError.LOCATION_TOO_LONG in state.errors,
                supportingText = { errorText(state.errors, EventError.LOCATION_TOO_LONG)?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.description,
                onValueChange = onDescriptionChanged,
                label = { Text(stringResource(R.string.field_description)) },
                isError = EventError.DESCRIPTION_TOO_LONG in state.errors,
                supportingText = { errorText(state.errors, EventError.DESCRIPTION_TOO_LONG)?.let { Text(it) } },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(R.string.field_color), style = MaterialTheme.typography.labelLarge)
            ColorPicker(selected = draft.colorArgb, onSelected = onColorChanged)
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun errorText(errors: Set<EventError>, vararg which: EventError): String? {
    val match = which.firstOrNull { it in errors } ?: return null
    return when (match) {
        EventError.TITLE_BLANK -> stringResource(R.string.error_title_blank)
        EventError.TITLE_TOO_LONG -> stringResource(R.string.error_title_too_long, EventValidator.MAX_TITLE)
        EventError.END_BEFORE_START -> stringResource(R.string.error_end_before_start)
        EventError.DESCRIPTION_TOO_LONG -> stringResource(R.string.error_description_too_long, EventValidator.MAX_DESCRIPTION)
        EventError.LOCATION_TOO_LONG -> stringResource(R.string.error_location_too_long, EventValidator.MAX_LOCATION)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimeRow(
    label: String,
    date: LocalDate,
    time: LocalTime,
    showTime: Boolean,
    locale: Locale,
    onDate: (LocalDate) -> Unit,
    onTime: (LocalTime) -> Unit,
) {
    var pickDate by rememberSaveable { mutableStateOf(false) }
    var pickTime by rememberSaveable { mutableStateOf(false) }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(0.7f), style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.weight(1.6f)) {
            Text(DateFormatters.mediumDate(date, locale), maxLines = 1)
        }
        if (showTime) {
            OutlinedButton(onClick = { pickTime = true }, modifier = Modifier.padding(start = 8.dp).weight(1f)) {
                Text(DateFormatters.time(time, locale), maxLines = 1)
            }
        }
    }

    if (pickDate) {
        // Material's DatePicker works in UTC milliseconds; convert at the boundary only.
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        onDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    pickDate = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(state = pickerState) }
    }

    if (pickTime) {
        val context = LocalContext.current
        val pickerState = rememberTimePickerState(
            initialHour = time.hour,
            initialMinute = time.minute,
            is24Hour = DateFormat.is24HourFormat(context),
        )
        AlertDialog(
            onDismissRequest = { pickTime = false },
            confirmButton = {
                TextButton(onClick = {
                    onTime(LocalTime.of(pickerState.hour, pickerState.minute))
                    pickTime = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.cancel)) } },
            text = { TimePicker(state = pickerState) },
        )
    }
}

@Composable
private fun ColorPicker(selected: Int?, onSelected: (Int?) -> Unit) {
    val defaultLabel = stringResource(R.string.default_color)
    val ringColor = MaterialTheme.colorScheme.onSurface
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState()).fillMaxWidth()) {
        EventPalette.forEachIndexed { index, argb ->
            val label = stringResource(R.string.color_option, index + 1)
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .then(if (selected == argb) Modifier.border(BorderStroke(3.dp, ringColor), CircleShape) else Modifier)
                    .clickable { onSelected(argb) }
                    .semantics { contentDescription = label },
            )
        }
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(BorderStroke(if (selected == null) 3.dp else 1.dp, ringColor), CircleShape)
                .clickable { onSelected(null) }
                .semantics { contentDescription = defaultLabel },
        )
    }
}
