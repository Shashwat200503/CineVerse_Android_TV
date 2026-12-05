package com.cineverse.tv.data.repository

import com.cineverse.tv.data.mapper.*
import com.cineverse.tv.data.remote.TmdbApi
import com.cineverse.tv.data.remote.dto.PagedResponseDto
import com.cineverse.tv.domain.model.*
import com.cineverse.tv.util.MediaTypes
import com.cineverse.tv.util.safeCall
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepository @Inject constructor(private val api: TmdbApi) {

    private fun <T> UiState<List<T>>.emptyAware(): UiState<List<T>> =
        if (this is UiState.Success && this.data.isEmpty()) UiState.Empty else this

    private suspend fun list(type: String?, block: suspend () -> PagedResponseDto): UiState<List<MediaItem>> =
        safeCall { block().toMediaItems(type) }.emptyAware()

    // ---- Home rows ----
    suspend fun trending(window: String = "day") = list(null) { api.trending(window) }
    suspend fun nowPlayingMovies() = list(MediaTypes.MOVIE) { api.nowPlayingMovies() }
    suspend fun popularMovies() = list(MediaTypes.MOVIE) { api.popularMovies() }
    suspend fun upcomingMovies() = list(MediaTypes.MOVIE) { api.upcomingMovies() }
    suspend fun topRatedMovies() = list(MediaTypes.MOVIE) { api.topRatedMovies() }
    suspend fun popularTv() = list(MediaTypes.TV) { api.popularTv() }
    suspend fun onTheAirTv() = list(MediaTypes.TV) { api.onTheAirTv() }
    suspend fun airingTodayTv() = list(MediaTypes.TV) { api.airingTodayTv() }
    suspend fun topRatedTv() = list(MediaTypes.TV) { api.topRatedTv() }

    // ---- Genres ----
    suspend fun movieGenres(): UiState<List<Genre>> =
        safeCall { api.movieGenres().genres.orEmpty().map { it.toDomain() } }.emptyAware()

    suspend fun tvGenres(): UiState<List<Genre>> =
        safeCall { api.tvGenres().genres.orEmpty().map { it.toDomain() } }.emptyAware()

    // ---- Discover / filters ----
    suspend fun discover(
        type: String,
        genreId: Int? = null,
        year: Int? = null,
        minRating: Double? = null,
        sortBy: String = "popularity.desc",
        page: Int = 1
    ): UiState<List<MediaItem>> = list(type) {
        if (type == MediaTypes.TV)
            api.discoverTv(genreId?.toString(), sortBy, year, minRating, page)
        else
            api.discoverMovies(genreId?.toString(), sortBy, year, minRating, page)
    }

    // ---- Search ----
    suspend fun search(query: String): UiState<List<MediaItem>> =
        if (query.isBlank()) UiState.Empty else list(null) { api.searchMulti(query.trim()) }

    // ---- Details ----
    suspend fun details(id: Int, type: String): UiState<MediaDetails> = safeCall {
        if (type == MediaTypes.TV) api.tvDetails(id).toDomain(type)
        else api.movieDetails(id).toDomain(type)
    }

    suspend fun episodes(tvId: Int, season: Int): UiState<List<Episode>> =
        safeCall { api.seasonDetails(tvId, season).episodes.orEmpty().map { it.toDomain() } }
            .emptyAware()

    // ---- Recommendations from a profile's recent items (My List / history) ----
    suspend fun recommendationsFor(seeds: List<MediaItem>): UiState<List<MediaItem>> =
        coroutineScope {
            val seedKeys = seeds.map { it.id to it.mediaType }.distinct()
            val merged = seedKeys.take(5).map { (id, type) ->
                async {
                    runCatching {
                        if (type == MediaTypes.TV) api.tvRecommendations(id)
                        else api.movieRecommendations(id)
                    }.getOrNull()?.toMediaItems(type).orEmpty()
                }
            }.awaitAll().flatten()
                .distinctBy { it.id to it.mediaType }
                .filter { (it.id to it.mediaType) !in seedKeys }
            if (merged.isEmpty()) UiState.Empty else UiState.Success(merged)
        }
}
