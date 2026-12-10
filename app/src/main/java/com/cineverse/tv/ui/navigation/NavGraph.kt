package com.cineverse.tv.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cineverse.tv.ui.home.HomeScreen
import com.cineverse.tv.ui.profile.ProfileScreen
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
                HomeScreen(onSwitchProfile = {
                    nav.navigate(Routes.PROFILES) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                })
            }

            // Next steps: composable(Routes.DETAILS) {...}, Routes.SEARCH, Routes.MY_LIST, Routes.PLAYER
        }
    }
}
