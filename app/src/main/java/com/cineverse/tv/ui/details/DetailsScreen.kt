package com.cineverse.tv.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.cineverse.tv.domain.model.CastMember
import com.cineverse.tv.domain.model.Episode
import com.cineverse.tv.domain.model.MediaDetails
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.domain.model.Season
import com.cineverse.tv.domain.model.UiState
import com.cineverse.tv.ui.components.CineButton
import com.cineverse.tv.ui.components.Dimens
import com.cineverse.tv.ui.components.ErrorInline
import com.cineverse.tv.ui.components.ErrorPanel
import com.cineverse.tv.ui.components.FocusableScale
import com.cineverse.tv.ui.components.PosterRow
import com.cineverse.tv.ui.components.RemoteImage
import com.cineverse.tv.ui.components.SectionTitle
import com.cineverse.tv.ui.theme.CineColors
import com.cineverse.tv.util.ImageUrl
import com.cineverse.tv.util.MediaTypes
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun DetailsScreen(
    type: String,
    id: Int,
    onPlay: (season: Int, episode: Int) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    vm: DetailsViewModel = hiltViewModel()
) {
    LaunchedEffect(type, id) { vm.load(id, type) }

    val details by vm.details.collectAsStateWithLifecycle()
    val episodes by vm.episodes.collectAsStateWithLifecycle()
    val selectedSeason by vm.selectedSeason.collectAsStateWithLifecycle()
    val inList by vm.isInList.collectAsStateWithLifecycle()

    when (val state = details) {
        is UiState.Loading -> CenterMessage("Loading...")
        is UiState.Empty -> CenterMessage("Nothing found.")
        is UiState.Error -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            ErrorPanel(state.message) { vm.load(id, type, force = true) }
        }
        is UiState.Success -> DetailsContent(
            d = state.data,
            episodes = episodes,
            selectedSeason = selectedSeason,
            inList = inList,
            onToggleList = vm::toggleMyList,
            onSelectSeason = vm::selectSeason,
            onPlay = onPlay,
            onItemClick = onItemClick
        )
    }
}

@Composable
private fun CenterMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = CineColors.Muted, fontSize = 20.sp)
    }
}

@Composable
private fun DetailsContent(
    d: MediaDetails,
    episodes: UiState<List<Episode>>,
    selectedSeason: Int,
    inList: Boolean,
    onToggleList: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onPlay: (season: Int, episode: Int) -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    val isTv = d.mediaType == MediaTypes.TV
    val playFocus = remember { FocusRequester() }

    // Focus the Play button when the screen opens
    LaunchedEffect(d.id) {
        repeat(5) {
            delay(200)
            if (runCatching { playFocus.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Hero(
                d = d,
                inList = inList,
                playFocus = playFocus,
                onPlay = { if (isTv) onPlay(selectedSeason, 1) else onPlay(0, 0) },
                onToggleList = onToggleList
            )
        }

        item {
            Text(
                text = d.overview.ifBlank { "No synopsis available." },
                color = Color(0xFFCFCFE0),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .padding(horizontal = Dimens.ScreenPadding, vertical = 14.dp)
            )
        }

        if (isTv && d.seasons.isNotEmpty()) {
            item {
                Column {
                    SectionTitle("Seasons")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(d.seasons) { s ->
                            SeasonChip(
                                season = s,
                                selected = s.seasonNumber == selectedSeason,
                                onClick = { onSelectSeason(s.seasonNumber) }
                            )
                        }
                    }
                    SectionTitle("Episodes")
                }
            }

            when (val e = episodes) {
                is UiState.Loading -> item {
                    Text(
                        "Loading episodes...",
                        color = CineColors.Muted,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(Dimens.ScreenPadding, 12.dp)
                    )
                }
                is UiState.Error -> item {
                    ErrorInline(e.message) { onSelectSeason(selectedSeason) }
                }
                is UiState.Success -> items(e.data) { ep ->
                    EpisodeRow(ep) { onPlay(selectedSeason, ep.episodeNumber) }
                }
                is UiState.Empty -> Unit
            }
        }

        if (d.cast.isNotEmpty()) {
            item {
                Column {
                    SectionTitle("Cast")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(d.cast) { c -> CastCard(c) }
                    }
                }
            }
        }

        if (d.recommendations.isNotEmpty()) {
            item { PosterRow("More Like This", d.recommendations, onItemClick) }
        }
    }
}

@Composable
private fun Hero(
    d: MediaDetails,
    inList: Boolean,
    playFocus: FocusRequester,
    onPlay: () -> Unit,
    onToggleList: () -> Unit
) {
    val year = d.releaseDate?.take(4)
    val meta = buildList {
        if (d.rating > 0) add("★ " + String.format(Locale.US, "%.1f", d.rating))
        if (!year.isNullOrBlank()) add(year)
        if (d.mediaType == MediaTypes.TV && d.seasons.isNotEmpty()) {
            add("${d.seasons.size} Season" + if (d.seasons.size > 1) "s" else "")
        }
        formatRuntime(d.runtimeMinutes)?.let { add(it) }
    }.joinToString("  •  ")

    Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
        if (d.backdropPath != null) {
            RemoteImage(ImageUrl.backdrop(d.backdropPath), d.title, Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().background(CineColors.Surface))
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(0f to Color(0xF20B0B12), 0.8f to Color.Transparent)
            )
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0.5f to Color.Transparent, 1f to CineColors.Background)
            )
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = Dimens.ScreenPadding, bottom = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            RemoteImage(
                url = ImageUrl.poster(d.posterPath),
                title = d.title,
                modifier = Modifier.size(110.dp, 165.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(20.dp))
            Column(modifier = Modifier.width(560.dp)) {
                Text(
                    text = d.title,
                    color = CineColors.OnBackground,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!d.tagline.isNullOrBlank()) {
                    Text(
                        text = d.tagline,
                        color = CineColors.Muted,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(meta, color = CineColors.Muted, fontSize = 14.sp)
                if (d.genres.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = d.genres.joinToString("  •  ") { it.name },
                        color = CineColors.Muted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CineButton(
                        text = "Play",
                        onClick = onPlay,
                        modifier = Modifier.focusRequester(playFocus),
                        compact = true
                    )
                    CineButton(
                        text = if (inList) "In My List  (remove)" else "Add to My List",
                        onClick = onToggleList,
                        primary = false,
                        compact = true
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonChip(season: Season, selected: Boolean, onClick: () -> Unit) {
    FocusableScale(onClick = onClick, shape = RoundedCornerShape(50), scaleOnFocus = 1.08f) { focused ->
        val bg = when {
            focused -> Color.White
            selected -> CineColors.Primary
            else -> CineColors.SurfaceVariant
        }
        Box(Modifier.background(bg).padding(horizontal = 20.dp, vertical = 10.dp)) {
            Text(
                text = season.name.ifBlank { "Season ${season.seasonNumber}" },
                color = if (focused) Color.Black else CineColors.OnBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EpisodeRow(ep: Episode, onClick: () -> Unit) {
    val meta = buildList {
        formatRuntime(ep.runtimeMinutes)?.let { add(it) }
        if (!ep.airDate.isNullOrBlank()) add(ep.airDate)
        if (ep.rating > 0) add("★ " + String.format(Locale.US, "%.1f", ep.rating))
    }.joinToString("  •  ")

    FocusableScale(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding, vertical = 5.dp),
        scaleOnFocus = 1.02f
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (focused) CineColors.SurfaceVariant else CineColors.Surface)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RemoteImage(
                url = ImageUrl.still(ep.stillPath),
                title = ep.name,
                modifier = Modifier.size(150.dp, 84.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${ep.episodeNumber}. ${ep.name}",
                    color = CineColors.OnBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (meta.isNotBlank()) {
                    Text(meta, color = CineColors.Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ep.overview,
                    color = CineColors.Muted,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CastCard(c: CastMember) {
    FocusableScale(onClick = {}, modifier = Modifier.width(96.dp)) { _ ->
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RemoteImage(
                url = ImageUrl.profile(c.profilePath),
                title = c.name,
                modifier = Modifier.size(72.dp).clip(CircleShape)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = c.name,
                color = CineColors.OnBackground,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = c.character.orEmpty(),
                color = CineColors.Muted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatRuntime(min: Int?): String? =
    min?.takeIf { it > 0 }?.let { if (it >= 60) "${it / 60}h ${it % 60}m" else "${it}m" }
