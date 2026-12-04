package com.cineverse.tv.domain.model

data class MediaItem(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val rating: Double,
    val releaseDate: String?,
    val mediaType: String          // "movie" or "tv"
)

data class Genre(val id: Int, val name: String)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String?,
    val profilePath: String?
)

data class Season(
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int,
    val posterPath: String?
)

data class Episode(
    val id: Int,
    val episodeNumber: Int,
    val name: String,
    val overview: String,
    val stillPath: String?,
    val runtimeMinutes: Int?,
    val airDate: String?,
    val rating: Double
)

data class MediaDetails(
    val id: Int,
    val mediaType: String,
    val title: String,
    val tagline: String?,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val rating: Double,
    val releaseDate: String?,
    val runtimeMinutes: Int?,
    val genres: List<Genre>,
    val cast: List<CastMember>,
    val recommendations: List<MediaItem>,
    val seasons: List<Season>      // empty for movies
)