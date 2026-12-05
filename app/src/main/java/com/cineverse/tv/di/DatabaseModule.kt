package com.cineverse.tv.di

import android.content.Context
import androidx.room.Room
import com.cineverse.tv.data.local.AppDatabase
import com.cineverse.tv.data.local.dao.ProfileDao
import com.cineverse.tv.data.local.dao.ProgressDao
import com.cineverse.tv.data.local.dao.WatchlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "cineverse.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()
    @Provides fun provideWatchlistDao(db: AppDatabase): WatchlistDao = db.watchlistDao()
    @Provides fun provideProgressDao(db: AppDatabase): ProgressDao = db.progressDao()
}
