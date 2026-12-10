package com.cineverse.tv.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val PROFILES = "profiles"
    const val HOME = "home"
    const val SEARCH = "search"
    const val MY_LIST = "mylist"

    // details/{type}/{id}   type = "movie" or "tv"
    const val DETAILS = "details/{type}/{id}"
    fun details(type: String, id: Int) = "details/$type/$id"

    // player/{type}/{id}?season=0&episode=0
    const val PLAYER = "player/{type}/{id}?season={season}&episode={episode}"
    fun player(type: String, id: Int, season: Int = 0, episode: Int = 0) =
        "player/$type/$id?season=$season&episode=$episode"
}
