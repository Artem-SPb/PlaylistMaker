package com.artspb.playlistmaker.player.ui

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.player.service.AudioPlayerState
import com.artspb.playlistmaker.player.service.MusicService
import com.artspb.playlistmaker.player.ui.models.AddTrackToPlaylistState
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.ui.components.NetworkConnectivityEffect
import com.artspb.playlistmaker.ui.components.PlaylistListItem
import com.artspb.playlistmaker.ui.components.PlaylistSnackbarHost
import com.artspb.playlistmaker.ui.components.PrimaryActionButton
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YpWhite
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.Locale

private var wasNotificationPermissionAskedInCompose = false

/**
 * Экран «Аудиоплеер» на Jetpack Compose.
 *
 * Полностью сохраняет всю логику 25-го спринта:
 * 1. Привязывается к `MusicService` через `bindService()` / `unbindService()` в `DisposableEffect`.
 * 2. При сворачивании приложения (`ON_STOP`) показывает foreground-уведомление, при возврате (`ON_START`) скрывает.
 * 3. Реализует добавление в избранное и `ModalBottomSheet` для добавления трека в плейлист.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(
    track: Track,
    onBackClick: () -> Unit,
    onNewPlaylistClick: () -> Unit,
    viewModel: MediaViewModel = koinViewModel(key = "player_${track.trackId}") { parametersOf(track) }
) {
    NetworkConnectivityEffect()

    val colors = PlaylistMakerTheme.colors
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentTrack by viewModel.trackInfo.observeAsState(track)
    val playerState by viewModel.playerState.observeAsState(AudioPlayerState.Default)
    val isFavorite by viewModel.isFavorite.observeAsState(track.isFavorite)
    val playlists by viewModel.playlists.observeAsState(emptyList())
    val addTrackState by viewModel.addTrackState.observeAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showPlaylistsSheet by remember { mutableStateOf(false) }
    var showPermissionRationale by remember { mutableStateOf(false) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !context.hasPostNotificationsPermission() &&
            !wasNotificationPermissionAskedInCompose
        ) {
            wasNotificationPermissionAskedInCompose = true
            if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            ) {
                showPermissionRationale = true
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    DisposableEffect(track.trackId) {
        val serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as MusicService.MusicServiceBinder
                viewModel.setAudioPlayerControl(binder.getService())
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                viewModel.removeAudioPlayerControl()
            }
        }

        val intent = Intent(context, MusicService::class.java).apply {
            putExtra(MusicService.EXTRA_SONG_URL, track.previewUrl.orEmpty())
            putExtra(MusicService.EXTRA_ARTIST_NAME, track.artistName)
            putExtra(MusicService.EXTRA_TRACK_NAME, track.trackName)
        }
        val bound = context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)

        onDispose {
            viewModel.removeAudioPlayerControl()
            if (bound) {
                context.unbindService(serviceConnection)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.hideNotification()
                Lifecycle.Event.ON_STOP -> {
                    val isChangingConfig = activity?.isChangingConfigurations == true
                    if (!isChangingConfig && context.hasPostNotificationsPermission()) {
                        viewModel.showNotificationIfPlaying()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(addTrackState) {
        when (val state = addTrackState) {
            is AddTrackToPlaylistState.Added -> {
                showPlaylistsSheet = false
                snackbarHostState.showSnackbar(
                    context.getString(R.string.track_added_to_playlist, state.playlistName)
                )
            }
            is AddTrackToPlaylistState.AlreadyExists -> {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.track_already_in_playlist, state.playlistName)
                )
            }
            null -> Unit
        }
    }

    val formattedTrackDuration = remember(currentTrack.trackTimeMillis) {
        SimpleDateFormat("mm:ss", Locale.getDefault()).format(currentTrack.trackTimeMillis)
    }
    val releaseYear = remember(currentTrack.releaseDate) {
        val date = currentTrack.releaseDate
        if (!date.isNullOrEmpty() && date.length >= 4) date.substring(0, 4) else ""
    }

    Scaffold(
        containerColor = colors.screenBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { PlaylistSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(start = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back_24),
                        contentDescription = null,
                        tint = colors.primaryText
                    )
                }
            }

            AsyncImage(
                model = currentTrack.getCoverArtwork(),
                contentDescription = null,
                placeholder = painterResource(id = R.drawable.ic_placeholder_large),
                error = painterResource(id = R.drawable.ic_placeholder_large),
                fallback = painterResource(id = R.drawable.ic_placeholder_large),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 20.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
            )

            Text(
                text = currentTrack.trackName,
                fontFamily = YsDisplayFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 22.sp,
                color = colors.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp)
            )

            Text(
                text = currentTrack.artistName,
                fontFamily = YsDisplayFontFamily,
                fontSize = 14.sp,
                color = colors.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 30.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(51.dp)
                        .clip(CircleShape)
                        .background(colors.playerButtonBackground)
                        .clickable {
                            viewModel.loadPlaylists()
                            showPlaylistsSheet = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add_to_playlist),
                        contentDescription = stringResource(id = R.string.player_add_button_description),
                        tint = YpWhite
                    )
                }

                Icon(
                    painter = painterResource(
                        id = if (playerState.isPlaying) {
                            R.drawable.ic_pause_circle
                        } else {
                            R.drawable.ic_play_circle
                        }
                    ),
                    contentDescription = stringResource(
                        id = if (playerState.isPlaying) {
                            R.string.player_pause_button_description
                        } else {
                            R.string.player_play_button_description
                        }
                    ),
                    tint = colors.primaryText,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .clickable(enabled = playerState.isPlayButtonEnabled) {
                            viewModel.onPlayButtonClicked()
                        }
                )

                Box(
                    modifier = Modifier
                        .size(51.dp)
                        .clip(CircleShape)
                        .background(colors.playerButtonBackground)
                        .clickable { viewModel.onFavoriteClicked() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
                        ),
                        contentDescription = stringResource(id = R.string.player_favorite_button_description)
                    )
                }
            }

            Text(
                text = playerState.progress,
                fontFamily = YsDisplayFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = colors.primaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            TrackDetailRow(
                label = stringResource(id = R.string.duration),
                value = formattedTrackDuration
            )

            if (!currentTrack.collectionName.isNullOrEmpty()) {
                TrackDetailRow(
                    label = stringResource(id = R.string.album),
                    value = currentTrack.collectionName.orEmpty()
                )
            }

            TrackDetailRow(
                label = stringResource(id = R.string.year),
                value = releaseYear
            )

            TrackDetailRow(
                label = stringResource(id = R.string.genre),
                value = currentTrack.primaryGenreName
            )

            TrackDetailRow(
                label = stringResource(id = R.string.country),
                value = currentTrack.country
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPlaylistsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showPlaylistsSheet = false },
            sheetState = sheetState,
            containerColor = colors.screenBackground,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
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
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.add_to_playlist_header),
                    fontFamily = YsDisplayFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 19.sp,
                    color = colors.primaryText,
                    modifier = Modifier.padding(top = 30.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                PrimaryActionButton(
                    text = stringResource(id = R.string.new_playlist_button),
                    onClick = {
                        showPlaylistsSheet = false
                        onNewPlaylistClick()
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = playlists,
                        key = { it.playlistId }
                    ) { playlist ->
                        PlaylistListItem(
                            playlist = playlist,
                            onClick = { viewModel.onPlaylistClicked(playlist) }
                        )
                    }
                }
            }
        }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text(text = stringResource(id = R.string.notification_permission_title)) },
            text = { Text(text = stringResource(id = R.string.notification_permission_rationale)) },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text(text = stringResource(id = R.string.cancel_button))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionRationale = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                ) {
                    Text(text = stringResource(id = R.string.allow_button))
                }
            }
        )
    }
}

@Composable
private fun TrackDetailRow(
    label: String,
    value: String
) {
    val colors = PlaylistMakerTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = YsDisplayFontFamily,
            fontSize = 13.sp,
            color = colors.secondaryText
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = value,
            fontFamily = YsDisplayFontFamily,
            fontSize = 13.sp,
            color = colors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun Context.hasPostNotificationsPermission(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
