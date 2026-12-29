package com.artspb.playlistmaker.medialibrary.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.ui.components.PlaylistSnackbarHost
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.io.File

/**
 * Экран «Редактировать» для редактирования существующего плейлиста на Jetpack Compose.
 * Переиспользует `PlaylistEditorContent`, предзаполняет данные, обрабатывает ошибки сохранения
 * и закрывается без диалога по кнопке «Назад».
 */
@Composable
fun EditPlaylistScreen(
    playlist: Playlist,
    onBackClick: () -> Unit,
    viewModel: EditPlaylistViewModel = koinViewModel(key = "edit_${playlist.playlistId}") {
        parametersOf(playlist)
    }
) {
    val context = LocalContext.current
    val colors = PlaylistMakerTheme.colors
    var name by rememberSaveable(playlist.playlistId) { mutableStateOf(playlist.name) }
    var description by rememberSaveable(playlist.playlistId) { mutableStateOf(playlist.description) }
    var newCoverUriString by rememberSaveable(playlist.playlistId) { mutableStateOf<String?>(null) }

    val isSaving by viewModel.isSaving.observeAsState(false)
    val updated by viewModel.playlistUpdated.observeAsState()
    val saveError by viewModel.saveError.observeAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(updated) {
        if (updated == true) {
            onBackClick()
        }
    }

    LaunchedEffect(saveError) {
        if (saveError == true) {
            snackbarHostState.showSnackbar(context.getString(R.string.playlist_save_error))
        }
    }

    val existingCoverFile = remember(playlist.coverImagePath) {
        playlist.coverImagePath?.takeIf { it.isNotEmpty() }?.let { File(it) }?.takeIf { it.exists() }
    }
    val coverModel: Any? = newCoverUriString?.let { Uri.parse(it) } ?: existingCoverFile

    Scaffold(
        containerColor = colors.screenBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { PlaylistSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            PlaylistEditorContent(
                title = stringResource(id = R.string.edit_playlist_title),
                submitButtonText = stringResource(id = R.string.save_button),
                name = name,
                onNameChange = { name = it },
                description = description,
                onDescriptionChange = { description = it },
                coverModel = coverModel,
                onCoverSelected = { uri -> newCoverUriString = uri.toString() },
                isSubmitEnabled = name.isNotBlank() && !isSaving,
                onBackClick = onBackClick,
                onSubmitClick = {
                    if (name.isNotBlank() && !isSaving) {
                        viewModel.savePlaylistChanges(name, description, newCoverUriString)
                    }
                }
            )
        }
    }
}
