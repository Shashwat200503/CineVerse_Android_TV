package com.cineverse.tv.data.mapper

import com.cineverse.tv.data.remote.dto.*
import com.cineverse.tv.domain.model.*
import com.cineverse.tv.util.MediaTypes

fun MediaDto.toDomain(defaultType: String? = null) = MediaItem(
    id = id,
    title = title ?: name ?: "",
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    rating = voteAverage ?: 0.0,
    releaseDate = (releaseDate ?: firstAirDate)?.takeIf { it.isNotBlank() },
    mediaType = mediaType ?: defaultType ?: MediaTypes.MOVIE
)

// Drops people (search/trending can return them) and items with no title
fun PagedResponseDto.toMediaItems(defaultType: String? = null): List<MediaItem> =
    results.orEmpty()
        .filter { it.mediaType != "person" }
        .map { it.toDomain(defaultType) }
        .filter { it.title.isNotBlank() }

fun GenreDto.toDomain() = Genre(id, name.orEmpty())

fun CastDto.toDomain() = CastMember(id, name.orEmpty(), character, profilePath)

fun SeasonDto.toDomain() = Season(seasonNumber, name.orEmpty(), episodeCount ?: 0, posterPath)

fun EpisodeDto.toDomain() = Episode(
    id = id,
    episodeNumber = episodeNumber,
    name = name.orEmpty(),
    overview = overview.orEmpty(),
    stillPath = stillPath,
    runtimeMinutes = runtime,
    airDate = airDate,
    rating = voteAverage ?: 0.0
)

fun DetailsDto.toDomain(type: String) = MediaDetails(
    id = id,
    mediaType = type,
    title = title ?: name ?: "",
    tagline = tagline?.takeIf { it.isNotBlank() },
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    rating = voteAverage ?: 0.0,
    releaseDate = (releaseDate ?: firstAirDate)?.takeIf { it.isNotBlank() },
    runtimeMinutes = runtime ?: episodeRunTime?.firstOrNull(),
    genres = genres.orEmpty().map { it.toDomain() },
    cast = credits?.cast.orEmpty().take(20).map { it.toDomain() },
    recommendations = recommendations?.toMediaItems(type).orEmpty(),
    seasons = seasons.orEmpty().filter { it.seasonNumber > 0 }.map { it.toDomain() }
)
