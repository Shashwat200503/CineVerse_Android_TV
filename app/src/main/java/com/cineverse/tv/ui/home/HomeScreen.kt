package com.cineverse.tv.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.cineverse.tv.ui.components.CineButton
import com.cineverse.tv.ui.theme.CineColors

/** PLACEHOLDER. The real Home screen (banner + rows) replaces this file in the next step. */
@Composable
fun HomeScreen(onSwitchProfile: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Home",
            color = CineColors.OnBackground,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Text("Rows and banner arrive in the next step", color = CineColors.Muted, fontSize = 22.sp)
        Spacer(Modifier.height(32.dp))
        CineButton(text = "Switch profile", onClick = onSwitchProfile, primary = false)
    }
}
