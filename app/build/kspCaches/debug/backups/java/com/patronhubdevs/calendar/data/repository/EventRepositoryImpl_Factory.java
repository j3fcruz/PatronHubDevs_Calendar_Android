package com.patronhubdevs.calendar.data.repository;

import com.patronhubdevs.calendar.data.local.dao.EventDao;
import com.patronhubdevs.calendar.domain.events.EventChangeNotifier;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class EventRepositoryImpl_Factory implements Factory<EventRepositoryImpl> {
  private final Provider<EventDao> daoProvider;

  private final Provider<EventChangeNotifier> changeNotifierProvider;

  public EventRepositoryImpl_Factory(Provider<EventDao> daoProvider,
      Provider<EventChangeNotifier> changeNotifierProvider) {
    this.daoProvider = daoProvider;
    this.changeNotifierProvider = changeNotifierProvider;
  }

  @Override
  public EventRepositoryImpl get() {
    return newInstance(daoProvider.get(), changeNotifierProvider.get());
  }

  public static EventRepositoryImpl_Factory create(Provider<EventDao> daoProvider,
      Provider<EventChangeNotifier> changeNotifierProvider) {
    return new EventRepositoryImpl_Factory(daoProvider, changeNotifierProvider);
  }

  public static EventRepositoryImpl newInstance(EventDao dao, EventChangeNotifier changeNotifier) {
    return new EventRepositoryImpl(dao, changeNotifier);
  }
}
