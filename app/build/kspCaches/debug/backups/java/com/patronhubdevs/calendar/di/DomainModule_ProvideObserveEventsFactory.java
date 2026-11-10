package com.patronhubdevs.calendar.di;

import com.patronhubdevs.calendar.domain.events.EventRepository;
import com.patronhubdevs.calendar.domain.events.ObserveEventsInRangeUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DomainModule_ProvideObserveEventsFactory implements Factory<ObserveEventsInRangeUseCase> {
  private final Provider<EventRepository> repoProvider;

  public DomainModule_ProvideObserveEventsFactory(Provider<EventRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveEventsInRangeUseCase get() {
    return provideObserveEvents(repoProvider.get());
  }

  public static DomainModule_ProvideObserveEventsFactory create(
      Provider<EventRepository> repoProvider) {
    return new DomainModule_ProvideObserveEventsFactory(repoProvider);
  }

  public static ObserveEventsInRangeUseCase provideObserveEvents(EventRepository repo) {
    return Preconditions.checkNotNullFromProvides(DomainModule.INSTANCE.provideObserveEvents(repo));
  }
}
