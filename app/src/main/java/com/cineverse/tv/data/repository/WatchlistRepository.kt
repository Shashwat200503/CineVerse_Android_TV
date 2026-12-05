package com.cineverse.tv.data.repository

import com.cineverse.tv.data.local.dao.WatchlistDao
import com.cineverse.tv.data.local.entity.WatchlistEntity
import com.cineverse.tv.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchlistRepository @Inject constructor(private val dao: WatchlistDao) {

    fun observe(profileId: Long): Flow<List<MediaItem>> =
        dao.observe(profileId).map { rows ->
            rows.map {
                MediaItem(it.tmdbId, it.title, it.overview, it.posterPath, it.backdropPath,
                    it.rating, it.releaseDate, it.mediaType)
            }
        }

    fun isInList(profileId: Long, id: Int, type: String): Flow<Boolean> =
        dao.observeIsInList(profileId, id, type)

    suspend fun add(profileId: Long, item: MediaItem) = dao.insert(
        WatchlistEntity(profileId, item.id, item.mediaType, item.title, item.overview,
            item.posterPath, item.backdropPath, item.rating, item.releaseDate)
    )

    suspend fun remove(profileId: Long, id: Int, type: String) = dao.delete(profileId, id, type)
}
