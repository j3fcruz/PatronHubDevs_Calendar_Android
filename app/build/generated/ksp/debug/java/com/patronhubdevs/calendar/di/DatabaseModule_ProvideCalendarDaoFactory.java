package com.patronhubdevs.calendar.di;

import com.patronhubdevs.calendar.data.local.AppDatabase;
import com.patronhubdevs.calendar.data.local.dao.CalendarDao;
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
public final class DatabaseModule_ProvideCalendarDaoFactory implements Factory<CalendarDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideCalendarDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CalendarDao get() {
    return provideCalendarDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideCalendarDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideCalendarDaoFactory(dbProvider);
  }

  public static CalendarDao provideCalendarDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideCalendarDao(db));
  }
}
