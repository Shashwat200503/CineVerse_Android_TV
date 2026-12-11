package com.cineverse.tv.ui.home

import androidx.compose.animation.Crossfade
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.cineverse.tv.domain.model.Genre
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.domain.model.UiState
import com.cineverse.tv.ui.components.CineButton
import com.cineverse.tv.ui.components.ContinueCard
import com.cineverse.tv.ui.components.Dimens
import com.cineverse.tv.ui.components.ErrorPanel
import com.cineverse.tv.ui.components.GenreChip
import com.cineverse.tv.ui.components.MediaRow
import com.cineverse.tv.ui.components.PosterRow
import com.cineverse.tv.ui.components.SectionTitle
import com.cineverse.tv.ui.theme.CineColors
import com.cineverse.tv.util.ImageUrl
import com.cineverse.tv.util.MediaTypes
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeScreen(
    onItemClick: (MediaItem) -> Unit,
    onPlay: (type: String, id: Int, season: Int, episode: Int) -> Unit,
    onGenreClick: (Genre) -> Unit,
    onSearch: () -> Unit,
    onMyList: () -> Unit,
    onSwitchProfile: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val trendingDay by vm.trendingDay.state.collectAsStateWithLifecycle()
    val trendingWeek by vm.trendingWeek.state.collectAsStateWithLifecycle()
    val latestMovies by vm.latestMovies.state.collectAsStateWithLifecycle()
    val popularMovies by vm.popularMovies.state.collectAsStateWithLifecycle()
    val popularTv by vm.popularTv.state.collectAsStateWithLifecycle()
    val ongoingShows by vm.ongoingShows.state.collectAsStateWithLifecycle()
    val airingToday by vm.airingToday.state.collectAsStateWithLifecycle()
    val upcomingMovies by vm.upcomingMovies.state.collectAsStateWithLifecycle()
    val topRatedMovies by vm.topRatedMovies.state.collectAsStateWithLifecycle()
    val topRatedTv by vm.topRatedTv.state.collectAsStateWithLifecycle()
    val genres by vm.movieGenres.collectAsStateWithLifecycle()
    val recommendations by vm.recommendations.collectAsStateWithLifecycle()
    val myList by vm.myList.collectAsStateWithLifecycle()
    val continueWatching by vm.continueWatching.collectAsStateWithLifecycle()
    val featured by vm.featured.collectAsStateWithLifecycle()

    // Put focus on the banner's Play button the first time content appears.
    val playFocus = remember { FocusRequester() }
    var didFocus by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(featured.isNotEmpty()) {
        if (featured.isNotEmpty() && !didFocus) {
            repeat(5) {
                delay(200)
                if (runCatching { playFocus.requestFocus() }.isSuccess) {
                    didFocus = true
                    return@LaunchedEffect
                }
            }
        }
    }

    val offlineMessage = (trendingDay as? UiState.Error)?.message
    val everythingFailed = offlineMessage != null && popularMovies is UiState.Error

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            TopBar(onSearch = onSearch, onMyList = onMyList, onSwitchProfile = onSwitchProfile)
        }

        if (featured.isNotEmpty()) {
            item {
                FeaturedBanner(
                    items = featured,
                    playFocus = playFocus,
                    onPlay = {
                        val tv = it.mediaType == MediaTypes.TV
                        onPlay(it.mediaType, it.id, if (tv) 1 else 0, if (tv) 1 else 0)
                    },
                    onInfo = onItemClick
                )
            }
        }

        if (everythingFailed) {
            item { ErrorPanel(offlineMessage.orEmpty(), onRetry = vm::refresh) }
        } else {
            if (continueWatching.isNotEmpty()) {
                item {
                    Column {
                        SectionTitle("Continue Watching")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(continueWatching) { c ->
                                ContinueCard(
                                    item = c,
                                    onClick = { onPlay(c.mediaType, c.tmdbId, c.season, c.episode) }
                                )
                            }
                        }
                    }
                }
            }

            if (myList.isNotEmpty()) {
                item { PosterRow("My List", myList, onItemClick) }
            }

            item { MediaRow("Trending Today", trendingDay, { vm.trendingDay.load() }, onItemClick) }
            item { MediaRow("Trending This Week", trendingWeek, { vm.trendingWeek.load() }, onItemClick) }

            if (recommendations !is UiState.Loading) {
                item { MediaRow("Recommended for You", recommendations, vm::refresh, onItemClick) }
            }

            item { MediaRow("Latest Movies", latestMovies, { vm.latestMovies.load() }, onItemClick) }
            item { MediaRow("Popular Movies", popularMovies, { vm.popularMovies.load() }, onItemClick) }
            item { MediaRow("Popular TV Shows", popularTv, { vm.popularTv.load() }, onItemClick) }
            item { MediaRow("Ongoing Shows", ongoingShows, { vm.ongoingShows.load() }, onItemClick) }
            item { MediaRow("Airing Today", airingToday, { vm.airingToday.load() }, onItemClick) }
            item { MediaRow("Upcoming Movies", upcomingMovies, { vm.upcomingMovies.load() }, onItemClick) }
            item { MediaRow("Top Rated Movies", topRatedMovies, { vm.topRatedMovies.load() }, onItemClick) }
            item { MediaRow("Top Rated TV Shows", topRatedTv, { vm.topRatedTv.load() }, onItemClick) }

            val g = genres
            if (g is UiState.Success && g.data.isNotEmpty()) {
                item {
                    Column {
                        SectionTitle("Browse by Genre")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(g.data) { genre ->
                                GenreChip(genre = genre, onClick = { onGenreClick(genre) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(onSearch: () -> Unit, onMyList: () -> Unit, onSwitchProfile: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "CINEVERSE",
            color = CineColors.Primary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CineButton("Search", onSearch, primary = false, compact = true)
            CineButton("My List", onMyList, primary = false, compact = true)
            CineButton("Switch profile", onSwitchProfile, primary = false, compact = true)
        }
    }
}

@Composable
private fun FeaturedBanner(
    items: List<MediaItem>,
    playFocus: FocusRequester,
    onPlay: (MediaItem) -> Unit,
    onInfo: (MediaItem) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }

    // Auto-advance every 8 seconds
    LaunchedEffect(items.size) {
        while (items.size > 1) {
            delay(8000)
            index = (index + 1) % items.size
        }
    }

    val item = items[index.coerceIn(0, items.lastIndex)]
    val year = item.releaseDate?.take(4)
    val meta = buildList {
        if (item.rating > 0) add("★ " + String.format(Locale.US, "%.1f", item.rating))
        if (!year.isNullOrBlank()) add(year)
        add(if (item.mediaType == MediaTypes.TV) "TV Show" else "Movie")
    }.joinToString("  •  ")

    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
        Crossfade(targetState = item.backdropPath, label = "banner") { path ->
            AsyncImage(
                model = ImageUrl.backdrop(path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Gradients so the text stays readable
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(0f to Color(0xF20B0B12), 0.75f to Color.Transparent)
            )
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0.6f to Color.Transparent, 1f to CineColors.Background)
            )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = Dimens.ScreenPadding, bottom = 24.dp)
                .width(480.dp)
        ) {
            Text(
                text = item.title,
                color = CineColors.OnBackground,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(meta, color = CineColors.Muted, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.overview,
                color = Color(0xFFCFCFE0),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CineButton(
                    text = "Play",
                    onClick = { onPlay(item) },
                    modifier = Modifier.focusRequester(playFocus),
                    compact = true
                )
                CineButton(
                    text = "More info",
                    onClick = { onInfo(item) },
                    primary = false,
                    compact = true
                )
            }
        }

        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Dimens.ScreenPadding, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(if (i == index) 10.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (i == index) Color.White else CineColors.Muted)
                    )
                }
            }
        }
    }
}
