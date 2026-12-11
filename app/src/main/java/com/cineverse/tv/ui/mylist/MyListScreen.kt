package com.cineverse.tv.ui.mylist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.cineverse.tv.domain.model.MediaItem
import com.cineverse.tv.ui.components.Dimens
import com.cineverse.tv.ui.components.PosterCard
import com.cineverse.tv.ui.theme.CineColors

@Composable
fun MyListScreen(
    onItemClick: (MediaItem) -> Unit,
    vm: MyListViewModel = hiltViewModel()
) {
    val items by vm.items.collectAsStateWithLifecycle()
    val list = items

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "My List",
            color = CineColors.OnBackground,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = Dimens.ScreenPadding, top = 24.dp, bottom = 4.dp)
        )

        when {
            list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading...", color = CineColors.Muted, fontSize = 18.sp)
            }

            list.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Your list is empty",
                        color = CineColors.OnBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Open a movie or show and choose \"Add to My List\".",
                        color = CineColors.Muted,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = Dimens.CardWidth),
                contentPadding = PaddingValues(
                    horizontal = Dimens.ScreenPadding, vertical = 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(list) { item ->
                    PosterCard(item = item, onClick = { onItemClick(item) })
                }
            }
        }
    }
}
