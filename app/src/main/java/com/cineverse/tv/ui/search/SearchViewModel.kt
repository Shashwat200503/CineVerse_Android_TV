package com.cineverse.tv.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineverse.tv.data.repository.MediaRepository
import com.cineverse.tv.domain.model.*
import com.cineverse.tv.util.MediaTypes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class SearchFilters(
    val type: String? = null,          // null = movies and TV, or MediaTypes.MOVIE / MediaTypes.TV
    val genreId: Int? = null,          // applies when browsing (empty search box)
    val year: Int? = null,
    val minRating: Double? = null,     // 0.0 to 10.0
    val sortBy: String = "popularity.desc"
) {
    val isActive get() = type != null || genreId != null || year != null || minRating != null
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val media: MediaRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters

    private val _retry = MutableStateFlow(0)

    private val _movieGenres = MutableStateFlow<List<Genre>>(emptyList())
    val movieGenres: StateFlow<List<Genre>> = _movieGenres
    private val _tvGenres = MutableStateFlow<List<Genre>>(emptyList())
    val tvGenres: StateFlow<List<Genre>> = _tvGenres

    /** Empty = idle (nothing typed, no filter) or no results; the screen checks query/filters. */
    val results: StateFlow<UiState<List<MediaItem>>> =
        combine(_query.debounce(400).distinctUntilChanged(), _filters, _retry) { q, f, r ->
            Triple(q.trim(), f, r)
        }
            .distinctUntilChanged()
            .flatMapLatest { (q, f, _) ->
                flow<UiState<List<MediaItem>>> {
                    if (q.isBlank() && !f.isActive) {
                        emit(UiState.Empty)
                    } else {
                        emit(UiState.Loading)
                        emit(if (q.isNotBlank()) runSearch(q, f) else browse(f))
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Empty)

    init {
        viewModelScope.launch {
            (media.movieGenres() as? UiState.Success)?.let { _movieGenres.value = it.data }
            (media.tvGenres() as? UiState.Success)?.let { _tvGenres.value = it.data }
        }
    }

    // ---- Called by the UI ----
    fun onQueryChange(q: String) { _query.value = q }
    fun setType(type: String?) = _filters.update { it.copy(type = type) }
    fun setGenre(id: Int?) = _filters.update { it.copy(genreId = id) }
    fun setYear(year: Int?) = _filters.update { it.copy(year = year) }
    fun setMinRating(r: Double?) = _filters.update { it.copy(minRating = r) }
    fun setSort(sort: String) = _filters.update { it.copy(sortBy = sort) }
    fun clearFilters() { _filters.value = SearchFilters() }
    fun retry() { _retry.update { it + 1 } }

    // ---- Internals ----
    private suspend fun runSearch(q: String, f: SearchFilters): UiState<List<MediaItem>> =
        when (val r = media.search(q)) {
            is UiState.Success -> {
                // /search/multi has no filter params, so filter locally
                val minRating = f.minRating
                val year = f.year
                val filtered = r.data
                    .filter { f.type == null || it.mediaType == f.type }
                    .filter { minRating == null || it.rating >= minRating }
                    .filter { year == null || it.releaseDate?.startsWith(year.toString()) == true }
                if (filtered.isEmpty()) UiState.Empty else UiState.Success(filtered)
            }
            else -> r
        }

    private suspend fun browse(f: SearchFilters): UiState<List<MediaItem>> = coroutineScope {
        // Movie and TV genre ids differ, so a genre filter without a type defaults to movies
        val types = when {
            f.type != null -> listOf(f.type)
            f.genreId != null -> listOf(MediaTypes.MOVIE)
            else -> listOf(MediaTypes.MOVIE, MediaTypes.TV)
        }
        val responses = types.map { t ->
            async { media.discover(t, f.genreId, f.year, f.minRating, f.sortBy) }
        }.awaitAll()

        val lists = responses.mapNotNull { (it as? UiState.Success<List<MediaItem>>)?.data }
        if (lists.isEmpty()) {
            responses.firstOrNull { it is UiState.Error } ?: UiState.Empty
        } else {
            UiState.Success(interleave(lists))
        }
    }

    private fun <T> interleave(lists: List<List<T>>): List<T> {
        val out = ArrayList<T>()
        val max = lists.maxOf { it.size }
        for (i in 0 until max) lists.forEach { l -> l.getOrNull(i)?.let(out::add) }
        return out
    }
}
