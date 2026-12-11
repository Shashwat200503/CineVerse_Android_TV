package com.cineverse.tv.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cineverse.tv.ui.details.DetailsScreen
import com.cineverse.tv.ui.home.HomeScreen
import com.cineverse.tv.ui.mylist.MyListScreen
import com.cineverse.tv.ui.player.PlayerScreen
import com.cineverse.tv.ui.profile.ProfileScreen
import com.cineverse.tv.ui.search.SearchScreen
import com.cineverse.tv.ui.splash.SplashScreen
import com.cineverse.tv.ui.theme.CineColors

@Composable
fun CineNavGraph() {
    val nav = rememberNavController()

    Box(Modifier.fillMaxSize().background(CineColors.Background)) {
        NavHost(navController = nav, startDestination = Routes.SPLASH) {

            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    nav.navigate(Routes.PROFILES) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                })
            }

            composable(Routes.PROFILES) {
                ProfileScreen(onProfileSelected = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.PROFILES) { inclusive = true }
                    }
                })
            }

            composable(Routes.HOME) {
                HomeScreen(
                    onItemClick = { item -> nav.navigate(Routes.details(item.mediaType, item.id)) },
                    onPlay = { type, id, season, episode ->
                        nav.navigate(Routes.player(type, id, season, episode))
                    },
                    onGenreClick = { genre -> nav.navigate(Routes.search(genre.id)) },
                    onSearch = { nav.navigate(Routes.search()) },
                    onMyList = { nav.navigate(Routes.MY_LIST) },
                    onSwitchProfile = {
                        nav.navigate(Routes.PROFILES) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                Routes.DETAILS,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("id") { type = NavType.IntType }
                )
            ) { entry ->
                val type = entry.arguments?.getString("type").orEmpty()
                val id = entry.arguments?.getInt("id") ?: 0
                DetailsScreen(
                    type = type,
                    id = id,
                    onPlay = { season, episode ->
                        nav.navigate(Routes.player(type, id, season, episode))
                    },
                    onItemClick = { item -> nav.navigate(Routes.details(item.mediaType, item.id)) }
                )
            }

            composable(Routes.MY_LIST) {
                MyListScreen(
                    onItemClick = { item -> nav.navigate(Routes.details(item.mediaType, item.id)) }
                )
            }

            composable(
                Routes.SEARCH,
                arguments = listOf(navArgument("genre") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { entry ->
                SearchScreen(
                    initialGenre = entry.arguments?.getInt("genre") ?: -1,
                    onItemClick = { item -> nav.navigate(Routes.details(item.mediaType, item.id)) }
                )
            }

            composable(
                Routes.PLAYER,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("id") { type = NavType.IntType },
                    navArgument("season") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("episode") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { entry ->
                val args = entry.arguments
                PlayerScreen(
                    type = args?.getString("type").orEmpty(),
                    id = args?.getInt("id") ?: 0,
                    season = args?.getInt("season") ?: 0,
                    episode = args?.getInt("episode") ?: 0,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}
