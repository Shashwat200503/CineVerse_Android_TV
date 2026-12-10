package com.cineverse.tv.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val PROFILES = "profiles"
    const val HOME = "home"
    const val MY_LIST = "mylist"

    // search?genre=28   (genre is optional, -1 = none)
    const val SEARCH = "search?genre={genre}"
    fun search(genreId: Int? = null) = if (genreId == null) "search" else "search?genre=$genreId"

    // details/{type}/{id}   type = "movie" or "tv"
    const val DETAILS = "details/{type}/{id}"
    fun details(type: String, id: Int) = "details/$type/$id"

    // player/{type}/{id}?season=0&episode=0
    const val PLAYER = "player/{type}/{id}?season={season}&episode={episode}"
    fun player(type: String, id: Int, season: Int = 0, episode: Int = 0) =
        "player/$type/$id?season=$season&episode=$episode"
}
