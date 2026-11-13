package com.patronhubdevs.calendar.di

import android.content.Context
import androidx.room.Room
import com.patronhubdevs.calendar.data.local.AppDatabase
import com.patronhubdevs.calendar.data.local.DefaultCalendarSeeder
import com.patronhubdevs.calendar.data.local.Migrations
import com.patronhubdevs.calendar.data.local.dao.CalendarDao
import com.patronhubdevs.calendar.data.local.dao.EventDao
import com.patronhubdevs.calendar.data.local.dao.HolidayDao
import com.patronhubdevs.calendar.data.local.dao.SyncStateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(*Migrations.ALL)
            .addCallback(DefaultCalendarSeeder)
            .build() // Deliberately no fallbackToDestructiveMigration().

    @Provides fun provideEventDao(db: AppDatabase): EventDao = db.eventDao()
    @Provides fun provideCalendarDao(db: AppDatabase): CalendarDao = db.calendarDao()
    @Provides fun provideHolidayDao(db: AppDatabase): HolidayDao = db.holidayDao()
    @Provides fun provideSyncStateDao(db: AppDatabase): SyncStateDao = db.syncStateDao()
}
