package com.patronhubdevs.calendar.di;

import com.patronhubdevs.calendar.domain.events.EventRepository;
import com.patronhubdevs.calendar.domain.events.GetEventUseCase;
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
public final class DomainModule_ProvideGetEventFactory implements Factory<GetEventUseCase> {
  private final Provider<EventRepository> repoProvider;

  public DomainModule_ProvideGetEventFactory(Provider<EventRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public GetEventUseCase get() {
    return provideGetEvent(repoProvider.get());
  }

  public static DomainModule_ProvideGetEventFactory create(Provider<EventRepository> repoProvider) {
    return new DomainModule_ProvideGetEventFactory(repoProvider);
  }

  public static GetEventUseCase provideGetEvent(EventRepository repo) {
    return Preconditions.checkNotNullFromProvides(DomainModule.INSTANCE.provideGetEvent(repo));
  }
}
