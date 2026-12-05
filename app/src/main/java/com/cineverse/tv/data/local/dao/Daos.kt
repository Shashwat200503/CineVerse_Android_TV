package com.cineverse.tv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cineverse.tv.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getById(id: Long): ProfileEntity?

    @Insert suspend fun insert(profile: ProfileEntity): Long

    @Query("UPDATE profiles SET name = :name, avatarIndex = :avatarIndex WHERE id = :id")
    suspend fun update(id: Long, name: String, avatarIndex: Int)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE profileId = :profileId ORDER BY addedAt DESC")
    fun observe(profileId: Long): Flow<List<WatchlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE profileId = :profileId AND tmdbId = :tmdbId AND mediaType = :mediaType)")
    fun observeIsInList(profileId: Long, tmdbId: Int, mediaType: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE profileId = :profileId AND tmdbId = :tmdbId AND mediaType = :mediaType")
    suspend fun delete(profileId: Long, tmdbId: Int, mediaType: String)
}

@Dao
interface ProgressDao {
    // Unfinished items only (under 95% watched), newest first
    @Query("""
        SELECT * FROM progress
        WHERE profileId = :profileId AND positionMs > 0 AND durationMs > 0
          AND positionMs * 100 < durationMs * 95
        ORDER BY updatedAt DESC
    """)
    fun observeContinueWatching(profileId: Long): Flow<List<ProgressEntity>>

    @Query("""
        SELECT * FROM progress
        WHERE profileId = :profileId AND tmdbId = :tmdbId AND mediaType = :mediaType
          AND season = :season AND episode = :episode
    """)
    suspend fun get(profileId: Long, tmdbId: Int, mediaType: String, season: Int, episode: Int): ProgressEntity?

    @Query("SELECT * FROM progress WHERE profileId = :profileId ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun recent(profileId: Long, limit: Int): List<ProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ProgressEntity)

    @Query("DELETE FROM progress WHERE profileId = :profileId AND tmdbId = :tmdbId AND mediaType = :mediaType")
    suspend fun deleteFor(profileId: Long, tmdbId: Int, mediaType: String)
}
