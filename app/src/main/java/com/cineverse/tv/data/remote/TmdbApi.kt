package com.cineverse.tv.data.remote

import com.cineverse.tv.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    // Home rows
    @GET("trending/all/{window}")
    suspend fun trending(@Path("window") window: String): PagedResponseDto   // "day" or "week"

    @GET("movie/now_playing") suspend fun nowPlayingMovies(@Query("page") page: Int = 1): PagedResponseDto
    @GET("movie/popular") suspend fun popularMovies(@Query("page") page: Int = 1): PagedResponseDto
    @GET("movie/upcoming") suspend fun upcomingMovies(@Query("page") page: Int = 1): PagedResponseDto
    @GET("movie/top_rated") suspend fun topRatedMovies(@Query("page") page: Int = 1): PagedResponseDto

    @GET("tv/popular") suspend fun popularTv(@Query("page") page: Int = 1): PagedResponseDto
    @GET("tv/on_the_air") suspend fun onTheAirTv(@Query("page") page: Int = 1): PagedResponseDto
    @GET("tv/airing_today") suspend fun airingTodayTv(@Query("page") page: Int = 1): PagedResponseDto
    @GET("tv/top_rated") suspend fun topRatedTv(@Query("page") page: Int = 1): PagedResponseDto

    // Genres
    @GET("genre/movie/list") suspend fun movieGenres(): GenreListDto
    @GET("genre/tv/list") suspend fun tvGenres(): GenreListDto

    // Discover (filters). Null params are skipped automatically.
    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genres: String? = null,
        @Query("sort_by") sortBy: String? = "popularity.desc",
        @Query("primary_release_year") year: Int? = null,
        @Query("vote_average.gte") minRating: Double? = null,
        @Query("page") page: Int = 1
    ): PagedResponseDto

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("with_genres") genres: String? = null,
        @Query("sort_by") sortBy: String? = "popularity.desc",
        @Query("first_air_date_year") year: Int? = null,
        @Query("vote_average.gte") minRating: Double? = null,
        @Query("page") page: Int = 1
    ): PagedResponseDto

    // Search
    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): PagedResponseDto

    // Details
    @GET("movie/{id}")
    suspend fun movieDetails(
        @Path("id") id: Int,
        @Query("append_to_response") append: String = "credits,recommendations"
    ): DetailsDto

    @GET("tv/{id}")
    suspend fun tvDetails(
        @Path("id") id: Int,
        @Query("append_to_response") append: String = "credits,recommendations"
    ): DetailsDto

    @GET("tv/{id}/season/{season}")
    suspend fun seasonDetails(
        @Path("id") tvId: Int,
        @Path("season") seasonNumber: Int
    ): SeasonDetailsDto

    // Recommendations (used to build the per-profile row)
    @GET("movie/{id}/recommendations")
    suspend fun movieRecommendations(@Path("id") id: Int): PagedResponseDto

    @GET("tv/{id}/recommendations")
    suspend fun tvRecommendations(@Path("id") id: Int): PagedResponseDto
}