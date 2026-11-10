package com.patronhubdevs.calendar.di;

import com.patronhubdevs.calendar.core.common.IdGenerator;
import com.patronhubdevs.calendar.core.datetime.TimeProvider;
import com.patronhubdevs.calendar.domain.events.EventRepository;
import com.patronhubdevs.calendar.domain.events.SaveEventUseCase;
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
public final class DomainModule_ProvideSaveEventFactory implements Factory<SaveEventUseCase> {
  private final Provider<EventRepository> repoProvider;

  private final Provider<TimeProvider> timeProvider;

  private final Provider<IdGenerator> idsProvider;

  public DomainModule_ProvideSaveEventFactory(Provider<EventRepository> repoProvider,
      Provider<TimeProvider> timeProvider, Provider<IdGenerator> idsProvider) {
    this.repoProvider = repoProvider;
    this.timeProvider = timeProvider;
    this.idsProvider = idsProvider;
  }

  @Override
  public SaveEventUseCase get() {
    return provideSaveEvent(repoProvider.get(), timeProvider.get(), idsProvider.get());
  }

  public static DomainModule_ProvideSaveEventFactory create(Provider<EventRepository> repoProvider,
      Provider<TimeProvider> timeProvider, Provider<IdGenerator> idsProvider) {
    return new DomainModule_ProvideSaveEventFactory(repoProvider, timeProvider, idsProvider);
  }

  public static SaveEventUseCase provideSaveEvent(EventRepository repo, TimeProvider time,
      IdGenerator ids) {
    return Preconditions.checkNotNullFromProvides(DomainModule.INSTANCE.provideSaveEvent(repo, time, ids));
  }
}
