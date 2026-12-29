package com.artspb.playlistmaker.main.ui

import android.net.Uri
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.search.domain.models.Track
import com.google.gson.Gson

/**
 * Маршруты Navigation Compose для всех экранов Playlist Maker.
 */
object PlaylistMakerRoutes {
    const val SEARCH = "search"
    const val MEDIALIBRARY = "medialibrary"
    const val SETTINGS = "settings"
    const val CREATE_PLAYLIST = "create_playlist"

    const val ARG_TRACK_JSON = "trackJson"
    const val AUDIO_PLAYER = "audio_player/{$ARG_TRACK_JSON}"

    const val ARG_PLAYLIST_ID = "playlistId"
    const val PLAYLIST_DETAILS = "playlist_details/{$ARG_PLAYLIST_ID}"

    const val ARG_PLAYLIST_JSON = "playlistJson"
    const val EDIT_PLAYLIST = "edit_playlist/{$ARG_PLAYLIST_JSON}"

    val rootRoutes = setOf(SEARCH, MEDIALIBRARY, SETTINGS)

    fun audioPlayer(track: Track, gson: Gson): String {
        val encoded = Uri.encode(gson.toJson(track))
        return "audio_player/$encoded"
    }

    fun playlistDetails(playlistId: Long): String {
        return "playlist_details/$playlistId"
    }

    fun editPlaylist(playlist: Playlist, gson: Gson): String {
        val encoded = Uri.encode(gson.toJson(playlist))
        return "edit_playlist/$encoded"
    }
}
