package com.cineverse.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

/** CineVerse brand palette. Dark only: there is no light theme in this app. */
object CineColors {
    val Background = Color(0xFF0B0B12)
    val Surface = Color(0xFF16161F)
    val SurfaceVariant = Color(0xFF242433)
    val Primary = Color(0xFFE50F5E)       // CineVerse magenta
    val Accent = Color(0xFF7C4DFF)        // violet
    val OnBackground = Color(0xFFF2F2F7)
    val Muted = Color(0xFF9A9AB0)
    val Focus = Color.White
    val Danger = Color(0xFFFF5252)
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CineVerseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CineColors.Primary,
            background = CineColors.Background,
            surface = CineColors.Surface,
            onBackground = CineColors.OnBackground,
            onSurface = CineColors.OnBackground
        ),
        content = content
    )
}
