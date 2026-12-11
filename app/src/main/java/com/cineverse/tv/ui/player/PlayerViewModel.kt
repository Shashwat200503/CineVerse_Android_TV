package com.cineverse.tv.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineverse.tv.data.repository.ActiveProfile
import com.cineverse.tv.data.repository.MediaRepository
import com.cineverse.tv.data.repository.ProgressRepository
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.domain.model.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val media: MediaRepository,
    private val progress: ProgressRepository,
    private val active: ActiveProfile
) : ViewModel() {

    data class Info(val item: MediaItem, val resumeMs: Long)

    private val _info = MutableStateFlow<Info?>(null)   // null = still loading
    val info: StateFlow<Info?> = _info

    private var loadedKey: String? = null
    private var season = 0
    private var episode = 0

    fun load(type: String, id: Int, season: Int, episode: Int) {
        val key = "$type-$id-$season-$episode"
        if (loadedKey == key) return
        loadedKey = key
        this.season = season
        this.episode = episode

        viewModelScope.launch {
            val details = (media.details(id, type) as? UiState.Success)?.data
            val item = MediaItem(
                id = id,
                title = details?.title ?: "Now playing",
                overview = details?.overview.orEmpty(),
                posterPath = details?.posterPath,
                backdropPath = details?.backdropPath,
                rating = details?.rating ?: 0.0,
                releaseDate = details?.releaseDate,
                mediaType = type
            )
            val profileId = active.id.value
            val resume = if (profileId != null) {
                progress.resumePosition(profileId, id, type, season, episode)
            } else 0L
            _info.value = Info(item, resume)
        }
    }

    /** Saves the playback position for the active profile (survives leaving the screen). */
    fun saveProgress(positionMs: Long, durationMs: Long) {
        val profileId = active.id.value ?: return
        val item = _info.value?.item ?: return
        if (durationMs <= 0) return
        // NonCancellable: the screen is often closed right after this call, and the
        // ViewModel scope is cancelled with it. The write is tiny, so let it finish.
        viewModelScope.launch(NonCancellable) {
            progress.save(profileId, item, positionMs, durationMs, season, episode)
        }
    }
}
