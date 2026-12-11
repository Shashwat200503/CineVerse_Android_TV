package com.cineverse.tv.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.domain.model.UiState
import com.cineverse.tv.ui.components.CineButton
import com.cineverse.tv.ui.components.Dimens
import com.cineverse.tv.ui.components.ErrorPanel
import com.cineverse.tv.ui.components.FocusableScale
import com.cineverse.tv.ui.components.LoadingSpinner
import com.cineverse.tv.ui.components.PosterCard
import com.cineverse.tv.ui.theme.CineColors
import com.cineverse.tv.util.MediaTypes
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun SearchScreen(
    initialGenre: Int,
    onItemClick: (MediaItem) -> Unit,
    vm: SearchViewModel = hiltViewModel()
) {
    val query by vm.query.collectAsStateWithLifecycle()
    val filters by vm.filters.collectAsStateWithLifecycle()
    val results by vm.results.collectAsStateWithLifecycle()
    val movieGenres by vm.movieGenres.collectAsStateWithLifecycle()
    val tvGenres by vm.tvGenres.collectAsStateWithLifecycle()

    // Apply the genre chosen on the Home screen once
    var applied by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(initialGenre) {
        if (!applied && initialGenre >= 0) {
            vm.setType(MediaTypes.MOVIE)
            vm.setGenre(initialGenre)
        }
        applied = true
    }

    // The text box keeps its own state so typing never lags
    var text by rememberSaveable { mutableStateOf(query) }
    val searchFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        repeat(5) {
            delay(200)
            if (runCatching { searchFocus.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }

    val genres = if (filters.type == MediaTypes.TV) tvGenres else movieGenres
    val thisYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val years = remember(thisYear) { (thisYear downTo thisYear - 14).toList() }

    Row(Modifier.fillMaxSize()) {

        // ---------- Left panel: search box + type + rating ----------
        LazyColumn(
            modifier = Modifier.width(270.dp).fillMaxHeight(),
            contentPadding = PaddingValues(start = Dimens.ScreenPadding, end = 12.dp, top = 22.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Search", color = CineColors.OnBackground, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            item {
                SearchField(
                    value = text,
                    onValueChange = {
                        text = it
                        vm.onQueryChange(it)
                    },
                    focusRequester = searchFocus
                )
            }

            item { SectionLabel("Type") }
            item {
                FilterChip("All", filters.type == null, fill = true) {
                    vm.setType(null)
                    vm.setGenre(null)
                }
            }
            item {
                FilterChip("Movies", filters.type == MediaTypes.MOVIE, fill = true) {
                    vm.setType(MediaTypes.MOVIE)
                    vm.setGenre(null)
                }
            }
            item {
                FilterChip("TV Shows", filters.type == MediaTypes.TV, fill = true) {
                    vm.setType(MediaTypes.TV)
                    vm.setGenre(null)
                }
            }

            item { SectionLabel("Minimum rating") }
            item { FilterChip("Any", filters.minRating == null, fill = true) { vm.setMinRating(null) } }
            listOf(6.0, 7.0, 8.0).forEach { r ->
                item {
                    FilterChip("${r.toInt()}+ stars", filters.minRating == r, fill = true) {
                        vm.setMinRating(r)
                    }
                }
            }

            item { Spacer(Modifier.height(6.dp)) }
            item {
                CineButton(
                    text = "Clear all",
                    onClick = {
                        text = ""
                        vm.onQueryChange("")
                        vm.clearFilters()
                    },
                    primary = false,
                    compact = true
                )
            }
        }

        // ---------- Right: genre + year chips and results ----------
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(end = Dimens.ScreenPadding, top = 14.dp)
        ) {
            if (genres.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip("Any genre", filters.genreId == null) { vm.setGenre(null) }
                    }
                    items(genres) { g ->
                        FilterChip(g.name, filters.genreId == g.id) {
                            if (filters.type == null) vm.setType(MediaTypes.MOVIE)
                            vm.setGenre(g.id)
                        }
                    }
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { FilterChip("Any year", filters.year == null) { vm.setYear(null) } }
                items(years) { y ->
                    FilterChip(y.toString(), filters.year == y) { vm.setYear(y) }
                }
            }

            val idle = query.isBlank() && !filters.isActive
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (val r = results) {
                    is UiState.Loading -> LoadingSpinner(
                        modifier = Modifier.align(Alignment.Center),
                        diameter = 48.dp
                    )

                    is UiState.Error -> Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ErrorPanel(r.message, onRetry = vm::retry)
                    }

                    is UiState.Empty -> Message(
                        title = if (idle) "Search movies and TV shows" else "No results found",
                        detail = if (idle) "Type a title, or pick a type, genre, year or rating."
                        else "Try a different title or fewer filters."
                    )

                    is UiState.Success -> Column(Modifier.fillMaxSize()) {
                        Text(
                            text = "${r.data.size} results",
                            color = CineColors.Muted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                        if (query.isNotBlank() && filters.genreId != null) {
                            Text(
                                text = "Genre applies when the search box is empty.",
                                color = CineColors.Muted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = Dimens.CardWidth),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            gridItems(r.data) { item ->
                                PosterCard(item = item, onClick = { onItemClick(item) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester
) {
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(color = CineColors.OnBackground, fontSize = 18.sp),
        cursorBrush = SolidColor(CineColors.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.moveFocus(FocusDirection.Down) }),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .border(
                        width = if (focused) 3.dp else 1.dp,
                        color = if (focused) CineColors.Focus else CineColors.SurfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .background(CineColors.Surface, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (value.isEmpty()) {
                    Text("Title, show or movie", color = CineColors.Muted, fontSize = 18.sp)
                }
                inner()
            }
        }
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = CineColors.Muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 10.dp)
    )
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    fill: Boolean = false,
    onClick: () -> Unit
) {
    FocusableScale(
        onClick = onClick,
        modifier = if (fill) Modifier.fillMaxWidth() else Modifier,
        shape = RoundedCornerShape(50),
        scaleOnFocus = 1.05f
    ) { focused ->
        val bg = when {
            focused -> Color.White
            selected -> CineColors.Primary
            else -> CineColors.SurfaceVariant
        }
        Box(
            modifier = (if (fill) Modifier.fillMaxWidth() else Modifier)
                .background(bg)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (focused) Color.Black else CineColors.OnBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun Message(title: String, detail: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = CineColors.OnBackground, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(detail, color = CineColors.Muted, fontSize = 15.sp)
        }
    }
}
