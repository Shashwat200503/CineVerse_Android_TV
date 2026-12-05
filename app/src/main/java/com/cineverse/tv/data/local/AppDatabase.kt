package com.cineverse.tv.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cineverse.tv.data.local.dao.*
import com.cineverse.tv.data.local.entity.*

@Database(
    entities = [ProfileEntity::class, WatchlistEntity::class, ProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun progressDao(): ProgressDao
}
