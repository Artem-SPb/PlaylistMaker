package com.artspb.playlistmaker.medialibrary.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.medialibrary.ui.models.PlaylistsState
import com.artspb.playlistmaker.ui.components.PlaceholderView
import com.artspb.playlistmaker.ui.components.PrimaryActionButton
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import org.koin.androidx.compose.koinViewModel
import java.io.File

/**
 * Вкладка «Плейлисты» экрана Медиатеки на Jetpack Compose.
 * Отображает кнопку «Новый плейлист» и сетку в 2 колонки (`LazyVerticalGrid`) или заглушку.
 */
@Composable
fun PlaylistsTabContent(
    onNewPlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    viewModel: PlaylistsViewModel = koinViewModel()
) {
    val state by viewModel.state.observeAsState(PlaylistsState.Empty)

    LaunchedEffect(Unit) {
        viewModel.fillData()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        PrimaryActionButton(
            text = stringResource(id = R.string.new_playlist_button),
            onClick = onNewPlaylistClick
        )

        when (val currentState = state) {
            is PlaylistsState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 46.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    PlaceholderView(
                        imageRes = R.drawable.ic_nothing_found,
                        message = stringResource(id = R.string.empty_playlists)
                    )
                }
            }

            is PlaylistsState.Content -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = currentState.playlists,
                        key = { it.playlistId }
                    ) { playlist ->
                        PlaylistGridCard(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistGridCard(
    playlist: Playlist,
    onClick: () -> Unit
) {
    val colors = PlaylistMakerTheme.colors
    val coverFile = remember(playlist.coverImagePath) {
        playlist.coverImagePath?.takeIf { it.isNotEmpty() }?.let { File(it) }?.takeIf { it.exists() }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = coverFile,
            contentDescription = null,
            placeholder = painterResource(id = R.drawable.ic_placeholder_large),
            error = painterResource(id = R.drawable.ic_placeholder_large),
            fallback = painterResource(id = R.drawable.ic_placeholder_large),
            contentScale = if (coverFile != null) ContentScale.Crop else ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = playlist.name,
            fontFamily = YsDisplayFontFamily,
            fontSize = 12.sp,
            color = colors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = pluralStringResource(
                id = R.plurals.tracks_count,
                count = playlist.tracksCount,
                playlist.tracksCount
            ),
            fontFamily = YsDisplayFontFamily,
            fontSize = 12.sp,
            color = colors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
