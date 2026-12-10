package com.cineverse.tv.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.cineverse.tv.ui.theme.CineColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated splash: a ring draws itself around a play button, the logo scales in,
 * then the CINEVERSE wordmark and tagline fade in, and we move on to profile selection.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val ring = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.7f) }
    val textAlpha = remember { Animatable(0f) }
    val tagAlpha = remember { Animatable(0f) }
    val finished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { logoScale.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
            launch { logoAlpha.animateTo(1f, tween(600)) }
            launch { ring.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
        }
        textAlpha.animateTo(1f, tween(500))
        tagAlpha.animateTo(1f, tween(500))
        delay(600)
        finished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(colors = listOf(Color(0xFF1B1033), CineColors.Background))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                modifier = Modifier
                    .size(180.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
            ) {
                val stroke = 12.dp.toPx()
                drawArc(
                    color = CineColors.Primary,
                    startAngle = -90f,
                    sweepAngle = 360f * ring.value,
                    useCenter = false,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val w = size.width
                val h = size.height
                val play = Path().apply {
                    moveTo(w * 0.40f, h * 0.30f)
                    lineTo(w * 0.72f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.70f)
                    close()
                }
                drawPath(play, color = Color.White)
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "CINEVERSE",
                color = CineColors.OnBackground,
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 10.sp,
                modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Your universe of movies & shows",
                color = CineColors.Muted,
                fontSize = 20.sp,
                modifier = Modifier.graphicsLayer { alpha = tagAlpha.value }
            )
        }
    }
}
