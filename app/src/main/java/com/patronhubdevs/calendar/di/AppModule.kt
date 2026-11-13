package com.patronhubdevs.calendar.di

import com.patronhubdevs.calendar.core.common.IdGenerator
import com.patronhubdevs.calendar.core.common.UuidGenerator
import com.patronhubdevs.calendar.core.datetime.SystemTimeProvider
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.data.repository.EventRepositoryImpl
import com.patronhubdevs.calendar.data.repository.HolidayRepositoryImpl
import com.patronhubdevs.calendar.domain.holidays.HolidayRepository
import com.patronhubdevs.calendar.domain.events.DeleteEventUseCase
import com.patronhubdevs.calendar.domain.events.EventChangeNotifier
import com.patronhubdevs.calendar.domain.events.EventRepository
import com.patronhubdevs.calendar.widget.GlanceEventChangeNotifier
import com.patronhubdevs.calendar.domain.events.GetEventUseCase
import com.patronhubdevs.calendar.domain.events.ObserveEventsInRangeUseCase
import com.patronhubdevs.calendar.domain.events.SaveEventUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    @Binds
    abstract fun bindHolidayRepository(impl: HolidayRepositoryImpl): HolidayRepository

    @Binds
    abstract fun bindEventChangeNotifier(impl: GlanceEventChangeNotifier): EventChangeNotifier
}

/** The domain layer stays free of DI annotations; use cases are assembled here. */
@Module
@InstallIn(SingletonComponent::class)
object DomainModule {
    @Provides @Singleton fun provideTimeProvider(): TimeProvider = SystemTimeProvider()
    @Provides @Singleton fun provideIdGenerator(): IdGenerator = UuidGenerator

    @Provides fun provideObserveEvents(repo: EventRepository) = ObserveEventsInRangeUseCase(repo)
    @Provides fun provideGetEvent(repo: EventRepository) = GetEventUseCase(repo)
    @Provides fun provideDeleteEvent(repo: EventRepository) = DeleteEventUseCase(repo)
    @Provides fun provideSaveEvent(repo: EventRepository, time: TimeProvider, ids: IdGenerator) =
        SaveEventUseCase(repo, time, ids)
}
