package com.cineverse.tv.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MediaDto(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "media_type") val mediaType: String? = null
)

@JsonClass(generateAdapter = true)
data class PagedResponseDto(
    val page: Int? = null,
    val results: List<MediaDto>? = null,
    @Json(name = "total_pages") val totalPages: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenreDto(val id: Int, val name: String? = null)

@JsonClass(generateAdapter = true)
data class GenreListDto(val genres: List<GenreDto>? = null)

@JsonClass(generateAdapter = true)
data class CastDto(
    val id: Int,
    val name: String? = null,
    val character: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null
)

@JsonClass(generateAdapter = true)
data class CreditsDto(val cast: List<CastDto>? = null)

@JsonClass(generateAdapter = true)
data class SeasonDto(
    @Json(name = "season_number") val seasonNumber: Int,
    val name: String? = null,
    @Json(name = "episode_count") val episodeCount: Int? = null,
    @Json(name = "poster_path") val posterPath: String? = null
)

@JsonClass(generateAdapter = true)
data class EpisodeDto(
    val id: Int,
    @Json(name = "episode_number") val episodeNumber: Int,
    val name: String? = null,
    val overview: String? = null,
    @Json(name = "still_path") val stillPath: String? = null,
    val runtime: Int? = null,
    @Json(name = "air_date") val airDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null
)

@JsonClass(generateAdapter = true)
data class SeasonDetailsDto(val episodes: List<EpisodeDto>? = null)

// Used for both /movie/{id} and /tv/{id}
@JsonClass(generateAdapter = true)
data class DetailsDto(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    val runtime: Int? = null,
    @Json(name = "episode_run_time") val episodeRunTime: List<Int>? = null,
    val genres: List<GenreDto>? = null,
    val credits: CreditsDto? = null,
    val recommendations: PagedResponseDto? = null,
    val seasons: List<SeasonDto>? = null
)