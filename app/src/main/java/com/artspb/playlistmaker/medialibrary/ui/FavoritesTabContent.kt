package com.artspb.playlistmaker.medialibrary.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.medialibrary.ui.models.FavoritesState
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.ui.components.PlaceholderView
import com.artspb.playlistmaker.ui.components.TrackListItem
import org.koin.androidx.compose.koinViewModel

/**
 * Вкладка «Избранные треки» экрана Медиатеки на Jetpack Compose.
 */
@Composable
fun FavoritesTabContent(
    onTrackClick: (Track) -> Unit,
    viewModel: FavoritesViewModel = koinViewModel()
) {
    val state by viewModel.state.observeAsState(FavoritesState.Empty)
    var lastClickTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        viewModel.fillData()
    }

    when (val currentState = state) {
        is FavoritesState.Empty -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 106.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                PlaceholderView(
                    imageRes = R.drawable.ic_nothing_found,
                    message = stringResource(id = R.string.empty_medialibrary)
                )
            }
        }

        is FavoritesState.Content -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
            ) {
                items(
                    items = currentState.tracks,
                    key = { it.trackId }
                ) { track ->
                    TrackListItem(
                        track = track,
                        onClick = {
                            val now = System.currentTimeMillis()
                            if (now - lastClickTime >= 1000L) {
                                lastClickTime = now
                                onTrackClick(track)
                            }
                        }
                    )
                }
            }
        }
    }
}
