package com.artspb.playlistmaker.medialibrary.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.artspb.playlistmaker.ui.components.PlaylistSnackbarHost
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.compose.koinViewModel

/**
 * Экран «Новый плейлист» на Jetpack Compose.
 * Переиспользует `PlaylistEditorContent`, отслеживает состояние сохранения/ошибки из ViewModel
 * и показывает диалог подтверждения при выходе с несохранёнными данными.
 */
@Composable
fun CreatePlaylistScreen(
    onBackClick: () -> Unit,
    onPlaylistCreated: (String) -> Unit,
    viewModel: CreatePlaylistViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val colors = PlaylistMakerTheme.colors
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }

    val isSubmitting by viewModel.isSaving.observeAsState(false)
    val createdPlaylistName by viewModel.playlistCreated.observeAsState()
    val saveError by viewModel.saveError.observeAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(createdPlaylistName) {
        val created = createdPlaylistName
        if (created != null) {
            onPlaylistCreated(created)
        }
    }

    LaunchedEffect(saveError) {
        if (saveError == true) {
            snackbarHostState.showSnackbar(context.getString(R.string.playlist_save_error))
        }
    }

    val handleBack: () -> Unit = {
        val hasUnsaved = selectedUriString != null || name.isNotEmpty() || description.isNotEmpty()
        if (hasUnsaved) {
            showExitDialog = true
        } else {
            onBackClick()
        }
    }

    BackHandler(onBack = handleBack)

    Scaffold(
        containerColor = colors.screenBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { PlaylistSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            PlaylistEditorContent(
                title = stringResource(id = R.string.new_playlist_title),
                submitButtonText = stringResource(id = R.string.create_button),
                name = name,
                onNameChange = { name = it },
                description = description,
                onDescriptionChange = { description = it },
                coverModel = selectedUriString?.let { Uri.parse(it) },
                onCoverSelected = { uri -> selectedUriString = uri.toString() },
                isSubmitEnabled = name.isNotBlank() && !isSubmitting,
                onBackClick = handleBack,
                onSubmitClick = {
                    if (name.isNotBlank() && !isSubmitting) {
                        viewModel.createPlaylist(name, description, selectedUriString)
                    }
                }
            )
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(text = stringResource(id = R.string.finish_playlist_creation_title)) },
            text = { Text(text = stringResource(id = R.string.finish_playlist_creation_message)) },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(text = stringResource(id = R.string.cancel_button))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onBackClick()
                    }
                ) {
                    Text(text = stringResource(id = R.string.finish_button))
                }
            }
        )
    }
}
