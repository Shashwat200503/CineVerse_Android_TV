package com.cineverse.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.cineverse.tv.domain.model.ContinueWatchingItem
import com.cineverse.tv.domain.model.Genre
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.ui.theme.CineColors
import com.cineverse.tv.util.ImageUrl
import com.cineverse.tv.util.MediaTypes
import java.util.Locale

/** Sizes tuned for the 960x540 dp Android TV 1080p screen. */
object Dimens {
    val ScreenPadding = 32.dp
    val CardWidth = 130.dp
    val CardHeight = 195.dp
    val WideCardWidth = 220.dp
    val WideCardHeight = 124.dp
}

@Composable
fun RemoteImage(url: String?, title: String, modifier: Modifier = Modifier) {
    if (url == null) {
        Box(modifier.background(CineColors.SurfaceVariant), contentAlignment = Alignment.Center) {
            Text(
                text = title.take(2).uppercase(),
                color = CineColors.Muted,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(CineColors.SurfaceVariant)
        )
    }
}

@Composable
fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    if (rating <= 0.0) return
    Box(
        modifier = modifier
            .padding(6.dp)
            .background(Color(0xCC000000), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "★ " + String.format(Locale.US, "%.1f", rating),
            color = Color(0xFFFFC107),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PosterCard(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.width(Dimens.CardWidth)) {
        FocusableScale(
            onClick = onClick,
            modifier = Modifier.size(Dimens.CardWidth, Dimens.CardHeight)
        ) {
            RemoteImage(ImageUrl.poster(item.posterPath), item.title, Modifier.fillMaxSize())
            RatingBadge(item.rating, Modifier.align(Alignment.TopEnd))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            color = CineColors.OnBackground,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ContinueCard(item: ContinueWatchingItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.width(Dimens.WideCardWidth)) {
        FocusableScale(
            onClick = onClick,
            modifier = Modifier.size(Dimens.WideCardWidth, Dimens.WideCardHeight)
        ) {
            RemoteImage(
                url = ImageUrl.backdrop(item.backdropPath) ?: ImageUrl.poster(item.posterPath),
                title = item.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color(0x66FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progressFraction)
                        .height(5.dp)
                        .background(CineColors.Primary)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            color = CineColors.OnBackground,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (item.mediaType == MediaTypes.TV && item.season > 0) {
            Text(
                text = "S${item.season} E${item.episode}",
                color = CineColors.Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun GenreChip(genre: Genre, onClick: () -> Unit) {
    FocusableScale(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        scaleOnFocus = 1.08f
    ) { focused ->
        Box(
            modifier = Modifier
                .background(if (focused) Color.White else CineColors.SurfaceVariant)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = genre.name,
                color = if (focused) Color.Black else CineColors.OnBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
