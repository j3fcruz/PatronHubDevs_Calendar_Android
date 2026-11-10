package com.patronhubdevs.calendar.di;

import com.patronhubdevs.calendar.domain.events.DeleteEventUseCase;
import com.patronhubdevs.calendar.domain.events.EventRepository;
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
public final class DomainModule_ProvideDeleteEventFactory implements Factory<DeleteEventUseCase> {
  private final Provider<EventRepository> repoProvider;

  public DomainModule_ProvideDeleteEventFactory(Provider<EventRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public DeleteEventUseCase get() {
    return provideDeleteEvent(repoProvider.get());
  }

  public static DomainModule_ProvideDeleteEventFactory create(
      Provider<EventRepository> repoProvider) {
    return new DomainModule_ProvideDeleteEventFactory(repoProvider);
  }

  public static DeleteEventUseCase provideDeleteEvent(EventRepository repo) {
    return Preconditions.checkNotNullFromProvides(DomainModule.INSTANCE.provideDeleteEvent(repo));
  }
}
