package com.cineverse.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.domain.model.UiState
import com.cineverse.tv.ui.theme.CineColors

private val RowPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 10.dp)

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        color = CineColors.OnBackground,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = Dimens.ScreenPadding, top = 16.dp)
    )
}

/** A titled row of poster cards that handles Loading / Error / Empty / Success. */
@Composable
fun MediaRow(
    title: String,
    state: UiState<List<MediaItem>>,
    onRetry: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    when (state) {
        is UiState.Loading -> Column {
            SectionTitle(title)
            SkeletonRow()
        }
        is UiState.Error -> Column {
            SectionTitle(title)
            ErrorInline(state.message, onRetry)
        }
        is UiState.Empty -> Unit
        is UiState.Success -> PosterRow(title, state.data, onItemClick)
    }
}

@Composable
fun PosterRow(title: String, items: List<MediaItem>, onItemClick: (MediaItem) -> Unit) {
    Column {
        SectionTitle(title)
        LazyRow(
            contentPadding = RowPadding,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items) { item ->
                PosterCard(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
private fun SkeletonRow() {
    LazyRow(
        contentPadding = RowPadding,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        userScrollEnabled = false
    ) {
        items(8) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(Dimens.CardWidth, Dimens.CardHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CineColors.Surface)
            )
        }
    }
}

@Composable
fun ErrorInline(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = Dimens.ScreenPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(message, color = CineColors.Muted, fontSize = 15.sp)
        CineButton(text = "Retry", onClick = onRetry, primary = false, compact = true)
    }
}

/** Full-width panel used when nothing could be loaded (for example no internet). */
@Composable
fun ErrorPanel(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Can't load content",
            color = CineColors.OnBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(message, color = CineColors.Muted, fontSize = 16.sp)
        Spacer(Modifier.height(20.dp))
        CineButton(text = "Retry", onClick = onRetry)
    }
}
