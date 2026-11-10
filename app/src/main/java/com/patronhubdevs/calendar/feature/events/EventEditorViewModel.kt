package com.patronhubdevs.calendar.feature.events

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.domain.events.DeleteEventUseCase
import com.patronhubdevs.calendar.domain.events.EventDraft
import com.patronhubdevs.calendar.domain.events.EventError
import com.patronhubdevs.calendar.domain.events.GetEventUseCase
import com.patronhubdevs.calendar.domain.events.SaveEventResult
import com.patronhubdevs.calendar.domain.events.SaveEventUseCase
import com.patronhubdevs.calendar.domain.events.toDraft
import com.patronhubdevs.calendar.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class EventEditorUiState(
    val isLoading: Boolean,
    val isEditing: Boolean,
    val draft: EventDraft,
    val errors: Set<EventError> = emptySet(),
    val isSaving: Boolean = false,
    /** True once the screen should close (saved, deleted, or the event no longer exists). */
    val finished: Boolean = false,
    val notFound: Boolean = false,
)

@HiltViewModel
class EventEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEvent: GetEventUseCase,
    private val saveEvent: SaveEventUseCase,
    private val deleteEvent: DeleteEventUseCase,
    timeProvider: TimeProvider,
) : ViewModel() {

    private val eventId: String? = savedStateHandle[Routes.ARG_EVENT_ID]
    private val initialDate: LocalDate = savedStateHandle.get<String>(Routes.ARG_DATE)
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        ?: timeProvider.today()

    private val _state = MutableStateFlow(
        EventEditorUiState(
            isLoading = eventId != null,
            isEditing = eventId != null,
            draft = EventDraft.forNewEvent(initialDate, timeProvider.zone()),
        ),
    )
    val state: StateFlow<EventEditorUiState> = _state.asStateFlow()

    init {
        if (eventId != null) {
            viewModelScope.launch {
                val event = getEvent(eventId)
                _state.update {
                    if (event == null) it.copy(isLoading = false, notFound = true, finished = true)
                    else it.copy(isLoading = false, draft = event.toDraft())
                }
            }
        }
    }

    private fun edit(transform: (EventDraft) -> EventDraft) =
        _state.update { it.copy(draft = transform(it.draft), errors = emptySet()) }

    fun onTitleChanged(v: String) = edit { it.copy(title = v) }
    fun onDescriptionChanged(v: String) = edit { it.copy(description = v) }
    fun onLocationChanged(v: String) = edit { it.copy(location = v) }
    fun onColorChanged(argb: Int?) = edit { it.copy(colorArgb = argb) }
    fun onAllDayChanged(v: Boolean) = edit { it.copy(isAllDay = v) }

    fun onStartDateChanged(d: LocalDate) = edit { it.withStart(d, it.startTime) }
    fun onStartTimeChanged(t: LocalTime) = edit { it.withStart(it.startDate, t) }
    fun onEndDateChanged(d: LocalDate) = edit { it.copy(endDate = d) }
    fun onEndTimeChanged(t: LocalTime) = edit { it.copy(endTime = t) }

    fun onSave() {
        if (_state.value.isSaving) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = saveEvent(_state.value.draft, eventId)
            _state.update {
                when (result) {
                    is SaveEventResult.Success -> it.copy(isSaving = false, finished = true)
                    is SaveEventResult.Invalid -> it.copy(isSaving = false, errors = result.errors)
                    SaveEventResult.NotFound -> it.copy(isSaving = false, notFound = true, finished = true)
                }
            }
        }
    }

    fun onDelete() {
        val id = eventId ?: return
        viewModelScope.launch {
            deleteEvent(id)
            _state.update { it.copy(finished = true) }
        }
    }
}
