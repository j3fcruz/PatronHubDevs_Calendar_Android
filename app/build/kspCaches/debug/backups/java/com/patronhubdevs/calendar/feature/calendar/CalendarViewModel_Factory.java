package com.patronhubdevs.calendar.feature.calendar;

import com.patronhubdevs.calendar.core.datetime.TimeProvider;
import com.patronhubdevs.calendar.domain.events.ObserveEventsInRangeUseCase;
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository;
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
public final class CalendarViewModel_Factory implements Factory<CalendarViewModel> {
  private final Provider<ObserveEventsInRangeUseCase> observeEventsProvider;

  private final Provider<HolidayRepository> holidayRepositoryProvider;

  private final Provider<TimeProvider> timeProvider;

  public CalendarViewModel_Factory(Provider<ObserveEventsInRangeUseCase> observeEventsProvider,
      Provider<HolidayRepository> holidayRepositoryProvider, Provider<TimeProvider> timeProvider) {
    this.observeEventsProvider = observeEventsProvider;
    this.holidayRepositoryProvider = holidayRepositoryProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public CalendarViewModel get() {
    return newInstance(observeEventsProvider.get(), holidayRepositoryProvider.get(), timeProvider.get());
  }

  public static CalendarViewModel_Factory create(
      Provider<ObserveEventsInRangeUseCase> observeEventsProvider,
      Provider<HolidayRepository> holidayRepositoryProvider, Provider<TimeProvider> timeProvider) {
    return new CalendarViewModel_Factory(observeEventsProvider, holidayRepositoryProvider, timeProvider);
  }

  public static CalendarViewModel newInstance(ObserveEventsInRangeUseCase observeEvents,
      HolidayRepository holidayRepository, TimeProvider timeProvider) {
    return new CalendarViewModel(observeEvents, holidayRepository, timeProvider);
  }
}
