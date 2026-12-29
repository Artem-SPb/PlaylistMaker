package com.artspb.playlistmaker.main.ui

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.artspb.playlistmaker.App
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.medialibrary.ui.CreatePlaylistScreen
import com.artspb.playlistmaker.medialibrary.ui.EditPlaylistScreen
import com.artspb.playlistmaker.medialibrary.ui.MedialibraryScreen
import com.artspb.playlistmaker.medialibrary.ui.PlaylistDetailsScreen
import com.artspb.playlistmaker.player.ui.AudioPlayerScreen
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.search.ui.SearchScreen
import com.artspb.playlistmaker.settings.domain.SettingsInteractor
import com.artspb.playlistmaker.settings.ui.SettingsScreen
import com.artspb.playlistmaker.ui.components.PlaylistSnackbarHost
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YpBlue
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import com.google.gson.Gson
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private data class BottomNavItem(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
)

/**
 * Корневая Composable-функция приложения с навигацией на базе Navigation Compose и `BottomAppBar`.
 *
 * Почему я вынес её в отдельный файл:
 * По критериям 27-го спринта (Уровень 3) в `MainActivity` не должно быть определений Composable-функций,
 * а навигация строится полностью на `NavHost` + `BottomAppBar` без фрагментов.
 */
@Composable
fun PlaylistMakerApp() {
    val context = LocalContext.current
    val settingsInteractor: SettingsInteractor = koinInject()
    val gson: Gson = koinInject()

    var isDarkTheme by remember {
        mutableStateOf(settingsInteractor.getThemeSettings().darkTheme)
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in PlaylistMakerRoutes.rootRoutes

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val bottomNavItems = remember {
        listOf(
            BottomNavItem(PlaylistMakerRoutes.SEARCH, R.string.search, R.drawable.ic_search_24),
            BottomNavItem(PlaylistMakerRoutes.MEDIALIBRARY, R.string.media_library, R.drawable.ic_library_24),
            BottomNavItem(PlaylistMakerRoutes.SETTINGS, R.string.settings, R.drawable.ic_settings_24)
        )
    }

    PlaylistMakerTheme(darkTheme = isDarkTheme) {
        val colors = PlaylistMakerTheme.colors

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.screenBackground,
            snackbarHost = { PlaylistSnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = colors.divider
                        )
                        BottomAppBar(
                            containerColor = colors.screenBackground,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                bottomNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    val itemColor = if (selected) YpBlue else colors.primaryText
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                if (!selected) {
                                                    navController.navigate(item.route) {
                                                        popUpTo(navController.graph.findStartDestination().id) {
                                                            saveState = true
                                                        }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = item.iconRes),
                                            contentDescription = stringResource(id = item.labelRes),
                                            tint = itemColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = stringResource(id = item.labelRes),
                                            fontFamily = YsDisplayFontFamily,
                                            fontSize = 12.sp,
                                            color = itemColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = PlaylistMakerRoutes.MEDIALIBRARY,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(route = PlaylistMakerRoutes.SEARCH) {
                    SearchScreen(
                        onTrackClick = { track ->
                            navController.navigate(PlaylistMakerRoutes.audioPlayer(track, gson))
                        }
                    )
                }

                composable(route = PlaylistMakerRoutes.MEDIALIBRARY) {
                    MedialibraryScreen(
                        onTrackClick = { track ->
                            navController.navigate(PlaylistMakerRoutes.audioPlayer(track, gson))
                        },
                        onNewPlaylistClick = {
                            navController.navigate(PlaylistMakerRoutes.CREATE_PLAYLIST)
                        },
                        onPlaylistClick = { playlist ->
                            navController.navigate(PlaylistMakerRoutes.playlistDetails(playlist.playlistId))
                        }
                    )
                }

                composable(route = PlaylistMakerRoutes.SETTINGS) {
                    SettingsScreen(
                        onThemeChanged = { dark ->
                            isDarkTheme = dark
                            (context.applicationContext as? App)?.switchTheme(dark)
                        }
                    )
                }

                composable(
                    route = PlaylistMakerRoutes.AUDIO_PLAYER,
                    arguments = listOf(
                        navArgument(PlaylistMakerRoutes.ARG_TRACK_JSON) {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val encodedJson = backStackEntry.arguments?.getString(PlaylistMakerRoutes.ARG_TRACK_JSON)
                    val track = remember(encodedJson) {
                        encodedJson?.let { gson.fromJson(Uri.decode(it), Track::class.java) }
                    }
                    if (track != null) {
                        AudioPlayerScreen(
                            track = track,
                            onBackClick = { navController.popBackStack() },
                            onNewPlaylistClick = {
                                navController.navigate(PlaylistMakerRoutes.CREATE_PLAYLIST)
                            }
                        )
                    }
                }

                composable(route = PlaylistMakerRoutes.CREATE_PLAYLIST) {
                    CreatePlaylistScreen(
                        onBackClick = { navController.popBackStack() },
                        onPlaylistCreated = { createdName ->
                            navController.popBackStack()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.playlist_created_toast, createdName)
                                )
                            }
                        }
                    )
                }

                composable(
                    route = PlaylistMakerRoutes.PLAYLIST_DETAILS,
                    arguments = listOf(
                        navArgument(PlaylistMakerRoutes.ARG_PLAYLIST_ID) {
                            type = NavType.LongType
                        }
                    )
                ) { backStackEntry ->
                    val playlistId = backStackEntry.arguments?.getLong(PlaylistMakerRoutes.ARG_PLAYLIST_ID) ?: 0L
                    PlaylistDetailsScreen(
                        playlistId = playlistId,
                        onBackClick = { navController.popBackStack() },
                        onTrackClick = { track ->
                            navController.navigate(PlaylistMakerRoutes.audioPlayer(track, gson))
                        },
                        onEditPlaylistClick = { playlist ->
                            navController.navigate(PlaylistMakerRoutes.editPlaylist(playlist, gson))
                        }
                    )
                }

                composable(
                    route = PlaylistMakerRoutes.EDIT_PLAYLIST,
                    arguments = listOf(
                        navArgument(PlaylistMakerRoutes.ARG_PLAYLIST_JSON) {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val encodedJson = backStackEntry.arguments?.getString(PlaylistMakerRoutes.ARG_PLAYLIST_JSON)
                    val playlist = remember(encodedJson) {
                        encodedJson?.let { gson.fromJson(Uri.decode(it), Playlist::class.java) }
                    }
                    if (playlist != null) {
                        EditPlaylistScreen(
                            playlist = playlist,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
