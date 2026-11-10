package com.patronhubdevs.calendar.feature.events;

import androidx.lifecycle.SavedStateHandle;
import com.patronhubdevs.calendar.core.datetime.TimeProvider;
import com.patronhubdevs.calendar.domain.events.DeleteEventUseCase;
import com.patronhubdevs.calendar.domain.events.GetEventUseCase;
import com.patronhubdevs.calendar.domain.events.SaveEventUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class EventEditorViewModel_Factory implements Factory<EventEditorViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<GetEventUseCase> getEventProvider;

  private final Provider<SaveEventUseCase> saveEventProvider;

  private final Provider<DeleteEventUseCase> deleteEventProvider;

  private final Provider<TimeProvider> timeProvider;

  public EventEditorViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<GetEventUseCase> getEventProvider, Provider<SaveEventUseCase> saveEventProvider,
      Provider<DeleteEventUseCase> deleteEventProvider, Provider<TimeProvider> timeProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.getEventProvider = getEventProvider;
    this.saveEventProvider = saveEventProvider;
    this.deleteEventProvider = deleteEventProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public EventEditorViewModel get() {
    return newInstance(savedStateHandleProvider.get(), getEventProvider.get(), saveEventProvider.get(), deleteEventProvider.get(), timeProvider.get());
  }

  public static EventEditorViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<GetEventUseCase> getEventProvider, Provider<SaveEventUseCase> saveEventProvider,
      Provider<DeleteEventUseCase> deleteEventProvider, Provider<TimeProvider> timeProvider) {
    return new EventEditorViewModel_Factory(savedStateHandleProvider, getEventProvider, saveEventProvider, deleteEventProvider, timeProvider);
  }

  public static EventEditorViewModel newInstance(SavedStateHandle savedStateHandle,
      GetEventUseCase getEvent, SaveEventUseCase saveEvent, DeleteEventUseCase deleteEvent,
      TimeProvider timeProvider) {
    return new EventEditorViewModel(savedStateHandle, getEvent, saveEvent, deleteEvent, timeProvider);
  }
}
