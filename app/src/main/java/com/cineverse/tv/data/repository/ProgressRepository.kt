package com.cineverse.tv.data.repository

import com.cineverse.tv.data.local.dao.ProgressDao
import com.cineverse.tv.data.local.entity.ProgressEntity
import com.cineverse.tv.domain.model.ContinueWatchingItem
import com.cineverse.tv.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepository @Inject constructor(private val dao: ProgressDao) {

    // One card per movie/show (the most recently watched episode)
    fun continueWatching(profileId: Long): Flow<List<ContinueWatchingItem>> =
        dao.observeContinueWatching(profileId).map { rows ->
            rows.distinctBy { it.tmdbId to it.mediaType }.map {
                ContinueWatchingItem(it.tmdbId, it.mediaType, it.title, it.posterPath,
                    it.backdropPath, it.season, it.episode, it.positionMs, it.durationMs)
            }
        }

    /** Saved position for resume, or 0 if none. Movies: season = 0, episode = 0. */
    suspend fun resumePosition(profileId: Long, id: Int, type: String,
                               season: Int = 0, episode: Int = 0): Long =
        dao.get(profileId, id, type, season, episode)?.let {
            // finished items restart from the beginning
            if (it.durationMs > 0 && it.positionMs * 100 >= it.durationMs * 95) 0L else it.positionMs
        } ?: 0L

    suspend fun save(profileId: Long, item: MediaItem, positionMs: Long, durationMs: Long,
                     season: Int = 0, episode: Int = 0) = dao.upsert(
        ProgressEntity(profileId, item.id, item.mediaType, season, episode, item.title,
            item.posterPath, item.backdropPath, positionMs, durationMs)
    )

    // Recent titles used as seeds for the Recommendations row
    suspend fun recentSeeds(profileId: Long, limit: Int = 5): List<MediaItem> =
        dao.recent(profileId, limit).map {
            MediaItem(it.tmdbId, it.title, "", it.posterPath, it.backdropPath, 0.0, null, it.mediaType)
        }
}
