package com.cineverse.tv.domain.model

data class Profile(val id: Long, val name: String, val avatarIndex: Int)

data class ContinueWatchingItem(
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val season: Int,          // 0 for movies
    val episode: Int,         // 0 for movies
    val positionMs: Long,
    val durationMs: Long
) {
    val progressFraction: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
}
