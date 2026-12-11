package com.cineverse.tv.ui.mylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineverse.tv.data.repository.ActiveProfile
import com.cineverse.tv.data.repository.WatchlistRepository
import com.cineverse.tv.domain.model.MediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MyListViewModel @Inject constructor(
    watchlist: WatchlistRepository,
    active: ActiveProfile
) : ViewModel() {

    /** null = loading, empty list = nothing saved yet. Follows the active profile. */
    val items: StateFlow<List<MediaItem>?> = active.id
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else watchlist.observe(id)
        }
        .map<List<MediaItem>, List<MediaItem>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
