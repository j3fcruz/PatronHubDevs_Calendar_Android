package com.patronhubdevs.calendar.feature.agenda;

import com.patronhubdevs.calendar.core.datetime.TimeProvider;
import com.patronhubdevs.calendar.domain.events.ObserveEventsInRangeUseCase;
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
public final class AgendaViewModel_Factory implements Factory<AgendaViewModel> {
  private final Provider<ObserveEventsInRangeUseCase> observeEventsProvider;

  private final Provider<TimeProvider> timeProvider;

  public AgendaViewModel_Factory(Provider<ObserveEventsInRangeUseCase> observeEventsProvider,
      Provider<TimeProvider> timeProvider) {
    this.observeEventsProvider = observeEventsProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public AgendaViewModel get() {
    return newInstance(observeEventsProvider.get(), timeProvider.get());
  }

  public static AgendaViewModel_Factory create(
      Provider<ObserveEventsInRangeUseCase> observeEventsProvider,
      Provider<TimeProvider> timeProvider) {
    return new AgendaViewModel_Factory(observeEventsProvider, timeProvider);
  }

  public static AgendaViewModel newInstance(ObserveEventsInRangeUseCase observeEvents,
      TimeProvider timeProvider) {
    return new AgendaViewModel(observeEvents, timeProvider);
  }
}
