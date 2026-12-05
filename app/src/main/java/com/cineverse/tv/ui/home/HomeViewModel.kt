package com.cineverse.tv.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineverse.tv.data.repository.*
import com.cineverse.tv.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val media: MediaRepository,
    private val watchlist: WatchlistRepository,
    private val progress: ProgressRepository,
    private val active: ActiveProfile
) : ViewModel() {

    /** One independent row: a failure here never affects the other rows. */
    inner class Row(private val fetch: suspend () -> UiState<List<MediaItem>>) {
        private val _state = MutableStateFlow<UiState<List<MediaItem>>>(UiState.Loading)
        val state: StateFlow<UiState<List<MediaItem>>> = _state
        fun load() {
            viewModelScope.launch {
                _state.value = UiState.Loading
                _state.value = fetch()
            }
        }
    }

    // ---- TMDB rows (collect each .state with collectAsStateWithLifecycle) ----
    val trendingDay = Row { media.trending("day") }
    val trendingWeek = Row { media.trending("week") }
    val latestMovies = Row { media.nowPlayingMovies() }
    val popularMovies = Row { media.popularMovies() }
    val popularTv = Row { media.popularTv() }
    val ongoingShows = Row { media.onTheAirTv() }
    val airingToday = Row { media.airingTodayTv() }
    val upcomingMovies = Row { media.upcomingMovies() }
    val topRatedMovies = Row { media.topRatedMovies() }
    val topRatedTv = Row { media.topRatedTv() }

    private val rows = listOf(
        trendingDay, trendingWeek, latestMovies, popularMovies, popularTv,
        ongoingShows, airingToday, upcomingMovies, topRatedMovies, topRatedTv
    )

    // ---- Genres row ----
    private val _movieGenres = MutableStateFlow<UiState<List<Genre>>>(UiState.Loading)
    val movieGenres: StateFlow<UiState<List<Genre>>> = _movieGenres

    // ---- Featured banner: top 5 trending items that have a backdrop ----
    val featured: StateFlow<List<MediaItem>> = trendingDay.state
        .map { s ->
            (s as? UiState.Success)?.data.orEmpty()
                .filter { it.backdropPath != null }.take(5)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---- Per-profile rows (switch automatically when the profile changes) ----
    val myList: StateFlow<List<MediaItem>> = active.id
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else watchlist.observe(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val continueWatching: StateFlow<List<ContinueWatchingItem>> = active.id
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else progress.continueWatching(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendations: StateFlow<UiState<List<MediaItem>>> = active.id
        .flatMapLatest { id ->
            if (id == null) {
                flowOf<UiState<List<MediaItem>>>(UiState.Empty)
            } else {
                watchlist.observe(id)
                    .map { list -> list.take(5) }
                    .distinctUntilChanged()
                    .mapLatest { listSeeds -> buildRecommendations(id, listSeeds) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    private suspend fun buildRecommendations(
        profileId: Long, listSeeds: List<MediaItem>
    ): UiState<List<MediaItem>> {
        val seeds = (listSeeds + progress.recentSeeds(profileId))
            .distinctBy { it.id to it.mediaType }
        return if (seeds.isEmpty()) UiState.Empty else media.recommendationsFor(seeds)
    }

    init { refresh() }

    /** Reloads everything. Call from a Retry button. */
    fun refresh() {
        rows.forEach { it.load() }
        viewModelScope.launch {
            _movieGenres.value = UiState.Loading
            _movieGenres.value = media.movieGenres()
        }
    }
}
