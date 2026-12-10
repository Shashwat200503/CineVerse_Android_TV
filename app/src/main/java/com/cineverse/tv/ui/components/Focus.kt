package com.cineverse.tv.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.cineverse.tv.ui.theme.CineColors

/**
 * Basic D-pad focusable container: grows and gets a white border when focused,
 * and reacts to the remote's centre/enter button via clickable.
 */
@Composable
fun FocusableScale(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scaleOnFocus: Float = 1.08f,
    shape: Shape = RoundedCornerShape(12.dp),
    content: @Composable BoxScope.(focused: Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) scaleOnFocus else 1f, label = "focusScale")

    Box(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(
                width = if (focused) 3.dp else 0.dp,
                color = if (focused) CineColors.Focus else Color.Transparent,
                shape = shape
            )
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        this.content(focused)
    }
}

@Composable
fun CineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    compact: Boolean = false
) {
    FocusableScale(
        onClick = onClick,
        modifier = modifier,
        scaleOnFocus = 1.06f,
        shape = RoundedCornerShape(50)
    ) { focused ->
        val bg = when {
            focused -> Color.White
            primary -> CineColors.Primary
            else -> CineColors.SurfaceVariant
        }
        val fg = if (focused) Color.Black else CineColors.OnBackground
        Box(
            modifier = Modifier
                .background(bg)
                .padding(
                    horizontal = if (compact) 20.dp else 32.dp,
                    vertical = if (compact) 8.dp else 14.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = fg,
                fontSize = if (compact) 15.sp else 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
