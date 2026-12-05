package com.cineverse.tv.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineverse.tv.data.repository.*
import com.cineverse.tv.domain.model.*
import com.cineverse.tv.util.MediaTypes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val media: MediaRepository,
    private val watchlist: WatchlistRepository,
    private val active: ActiveProfile
) : ViewModel() {

    private val _details = MutableStateFlow<UiState<MediaDetails>>(UiState.Loading)
    val details: StateFlow<UiState<MediaDetails>> = _details

    private val _episodes = MutableStateFlow<UiState<List<Episode>>>(UiState.Empty)
    val episodes: StateFlow<UiState<List<Episode>>> = _episodes

    private val _selectedSeason = MutableStateFlow(1)
    val selectedSeason: StateFlow<Int> = _selectedSeason

    private val key = MutableStateFlow<Pair<Int, String>?>(null)

    /** True when this title is in the active profile's My List. */
    val isInList: StateFlow<Boolean> = combine(active.id, key) { p, k -> p to k }
        .flatMapLatest { (p, k) ->
            if (p == null || k == null) flowOf(false)
            else watchlist.isInList(p, k.first, k.second)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    /** Call from the screen: load(id, "movie") or load(id, "tv"). Safe to call repeatedly. */
    fun load(id: Int, type: String, force: Boolean = false) {
        if (!force && key.value == (id to type) && _details.value is UiState.Success) return
        key.value = id to type
        viewModelScope.launch {
            _details.value = UiState.Loading
            val result = media.details(id, type)
            _details.value = result
            if (result is UiState.Success && type == MediaTypes.TV) {
                result.data.seasons.firstOrNull()?.let { selectSeason(it.seasonNumber) }
            }
        }
    }

    fun selectSeason(season: Int) {
        val k = key.value ?: return
        _selectedSeason.value = season
        viewModelScope.launch {
            _episodes.value = UiState.Loading
            _episodes.value = media.episodes(k.first, season)
        }
    }

    fun toggleMyList() {
        val profileId = active.id.value ?: return
        val d = (_details.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isInList.value) watchlist.remove(profileId, d.id, d.mediaType)
            else watchlist.add(
                profileId,
                MediaItem(d.id, d.title, d.overview, d.posterPath, d.backdropPath,
                    d.rating, d.releaseDate, d.mediaType)
            )
        }
    }
}
