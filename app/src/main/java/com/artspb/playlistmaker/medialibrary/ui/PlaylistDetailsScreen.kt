package com.artspb.playlistmaker.medialibrary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.ui.components.PlaylistListItem
import com.artspb.playlistmaker.ui.components.PlaylistSnackbarHost
import com.artspb.playlistmaker.ui.components.TrackListItem
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YpBlack
import com.artspb.playlistmaker.ui.theme.YpLightGray
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Экран «Плейлист» на Jetpack Compose.
 *
 * Использую `BottomSheetScaffold` для нескрываемого списка треков и `ModalBottomSheet`
 * для меню действий (Поделиться, Редактировать информацию, Удалить плейлист).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailsScreen(
    playlistId: Long,
    onBackClick: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onEditPlaylistClick: (Playlist) -> Unit,
    viewModel: PlaylistDetailsViewModel = koinViewModel(key = "playlist_$playlistId") {
        parametersOf(playlistId)
    }
) {
    val colors = PlaylistMakerTheme.colors
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val playlist by viewModel.playlist.observeAsState()
    val tracks by viewModel.tracks.observeAsState(emptyList())
    val playlistDeleted by viewModel.playlistDeleted.observeAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scaffoldState = rememberBottomSheetScaffoldState(snackbarHostState = snackbarHostState)

    var showMenuSheet by remember { mutableStateOf(false) }
    var trackToDelete by remember { mutableStateOf<Track?>(null) }
    var showDeletePlaylistDialog by remember { mutableStateOf(false) }
    var lastClickTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(playlistDeleted) {
        if (playlistDeleted == true) {
            onBackClick()
        }
    }

    val totalMinutes = remember(tracks) {
        val durationSum = tracks.sumOf { it.trackTimeMillis }
        SimpleDateFormat("mm", Locale.getDefault()).format(durationSum).toIntOrNull() ?: 0
    }
    val minutesString = pluralStringResource(id = R.plurals.minutes_count, count = totalMinutes, totalMinutes)
    val tracksString = pluralStringResource(id = R.plurals.tracks_count, count = tracks.size, tracks.size)

    val handleShare: () -> Unit = {
        val currentPlaylist = playlist
        if (currentPlaylist != null) {
            if (tracks.isEmpty()) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.empty_playlist_share_message)
                    )
                }
            } else {
                val trackFormat = SimpleDateFormat("mm:ss", Locale.getDefault())
                val countText = context.resources.getQuantityString(
                    R.plurals.tracks_count,
                    tracks.size,
                    tracks.size
                )
                val shareMessage = buildString {
                    appendLine(currentPlaylist.name)
                    if (currentPlaylist.description.isNotBlank()) {
                        appendLine(currentPlaylist.description)
                    }
                    appendLine(countText)
                    tracks.forEachIndexed { index, track ->
                        val formatted = trackFormat.format(track.trackTimeMillis)
                        append("${index + 1}. ${track.artistName} - ${track.trackName} ($formatted)")
                        if (index < tracks.lastIndex) appendLine()
                    }
                }
                viewModel.shareText(shareMessage)
            }
        }
    }

    val coverFile = remember(playlist?.coverImagePath) {
        playlist?.coverImagePath?.takeIf { it.isNotEmpty() }?.let { File(it) }?.takeIf { it.exists() }
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        containerColor = YpLightGray,
        sheetContainerColor = colors.screenBackground,
        sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        sheetPeekHeight = 240.dp,
        sheetDragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 12.dp)
                    .width(50.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(44.dp))
                    .background(colors.bottomSheetHandle)
            )
        },
        snackbarHost = { PlaylistSnackbarHost(hostState = snackbarHostState) },
        sheetContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                if (tracks.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.empty_playlist_tracks),
                        fontFamily = YsDisplayFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        color = colors.primaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = tracks,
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
                                },
                                onLongClick = { trackToDelete = track }
                            )
                        }
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(YpLightGray)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                AsyncImage(
                    model = coverFile,
                    contentDescription = null,
                    placeholder = painterResource(id = R.drawable.ic_placeholder_large),
                    error = painterResource(id = R.drawable.ic_placeholder_large),
                    fallback = painterResource(id = R.drawable.ic_placeholder_large),
                    contentScale = if (coverFile != null) ContentScale.Crop else ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(start = 4.dp, top = 4.dp)
                        .size(48.dp)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back_24),
                        contentDescription = null,
                        tint = YpBlack
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = playlist?.name.orEmpty(),
                    fontFamily = YsDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = YpBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val desc = playlist?.description.orEmpty()
                if (desc.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = desc,
                        fontFamily = YsDisplayFontFamily,
                        fontSize = 18.sp,
                        color = YpBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$minutesString • $tracksString",
                    fontFamily = YsDisplayFontFamily,
                    fontSize = 18.sp,
                    color = YpBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_share_24),
                        contentDescription = stringResource(id = R.string.menu_share),
                        tint = YpBlack,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(onClick = handleShare)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Icon(
                        painter = painterResource(id = R.drawable.ic_more_24),
                        contentDescription = null,
                        tint = YpBlack,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { showMenuSheet = true }
                    )
                }
            }
        }
    }

    if (showMenuSheet && playlist != null) {
        val currentPlaylist = playlist!!
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.screenBackground,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 12.dp)
                        .width(50.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(44.dp))
                        .background(colors.bottomSheetHandle)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                PlaylistListItem(playlist = currentPlaylist)

                Spacer(modifier = Modifier.height(8.dp))

                PlaylistMenuOption(
                    text = stringResource(id = R.string.menu_share),
                    onClick = {
                        showMenuSheet = false
                        handleShare()
                    }
                )

                PlaylistMenuOption(
                    text = stringResource(id = R.string.menu_edit_info),
                    onClick = {
                        showMenuSheet = false
                        onEditPlaylistClick(currentPlaylist)
                    }
                )

                PlaylistMenuOption(
                    text = stringResource(id = R.string.menu_delete_playlist),
                    onClick = {
                        showMenuSheet = false
                        showDeletePlaylistDialog = true
                    }
                )
            }
        }
    }

    val pendingTrackDelete = trackToDelete
    if (pendingTrackDelete != null) {
        AlertDialog(
            onDismissRequest = { trackToDelete = null },
            text = { Text(text = stringResource(id = R.string.delete_track_dialog_message)) },
            dismissButton = {
                TextButton(onClick = { trackToDelete = null }) {
                    Text(text = stringResource(id = R.string.dialog_no))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTrack(pendingTrackDelete)
                        trackToDelete = null
                    }
                ) {
                    Text(text = stringResource(id = R.string.dialog_yes))
                }
            }
        )
    }

    if (showDeletePlaylistDialog && playlist != null) {
        AlertDialog(
            onDismissRequest = { showDeletePlaylistDialog = false },
            title = { Text(text = stringResource(id = R.string.delete_playlist_dialog_title)) },
            text = {
                Text(
                    text = stringResource(
                        id = R.string.delete_playlist_dialog_message,
                        playlist!!.name
                    )
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeletePlaylistDialog = false }) {
                    Text(text = stringResource(id = R.string.dialog_no))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeletePlaylistDialog = false
                        viewModel.deletePlaylist()
                    }
                ) {
                    Text(text = stringResource(id = R.string.dialog_yes))
                }
            }
        )
    }
}

@Composable
private fun PlaylistMenuOption(
    text: String,
    onClick: () -> Unit
) {
    val colors = PlaylistMakerTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontFamily = YsDisplayFontFamily,
            fontSize = 16.sp,
            color = colors.primaryText
        )
    }
}
