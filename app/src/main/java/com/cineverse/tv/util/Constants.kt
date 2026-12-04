package com.cineverse.tv.util

object MediaTypes {
    const val MOVIE = "movie"
    const val TV = "tv"
}

object ImageUrl {
    private const val BASE = "https://image.tmdb.org/t/p/"
    fun poster(path: String?) = path?.let { "${BASE}w500$it" }
    fun backdrop(path: String?) = path?.let { "${BASE}w1280$it" }
    fun profile(path: String?) = path?.let { "${BASE}w185$it" }
    fun still(path: String?) = path?.let { "${BASE}w300$it" }
}