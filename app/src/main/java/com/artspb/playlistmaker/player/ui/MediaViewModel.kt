package com.artspb.playlistmaker.player.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artspb.playlistmaker.medialibrary.domain.db.FavoritesInteractor
import com.artspb.playlistmaker.medialibrary.domain.db.PlaylistsInteractor
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.player.service.AudioPlayerServiceControl
import com.artspb.playlistmaker.player.service.AudioPlayerState
import com.artspb.playlistmaker.player.ui.models.AddTrackToPlaylistState
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.util.SingleLiveData
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Моя ViewModel для экрана «Аудиоплеер» (слой Presentation).
 *
 * Почему я сделал именно так:
 * 1. Управление воспроизведением и таймер вынесены в `MusicService`, а ViewModel взаимодействует
 *    с сервисом только через интерфейс `AudioPlayerServiceControl`.
 * 2. Подписываюсь на `StateFlow<AudioPlayerState>` из сервиса и транслирую актуальное состояние
 *    (кнопка Play/Pause и таймер `mm:ss`) во фрагмент через `LiveData`.
 * 3. По событиям жизненного цикла экрана принимаю решение, нужно ли показывать или скрывать
 *    foreground-уведомление в шторке.
 */
class MediaViewModel(
    track: Track,
    private val favoritesInteractor: FavoritesInteractor,
    private val playlistsInteractor: PlaylistsInteractor
) : ViewModel() {

    private var currentTrack: Track = track

    private var audioPlayerControl: AudioPlayerServiceControl? = null

    private val _playerState = MutableLiveData<AudioPlayerState>(AudioPlayerState.Default())
    val playerState: LiveData<AudioPlayerState> = _playerState

    private val _trackInfo = MutableLiveData<Track>()
    val trackInfo: LiveData<Track> = _trackInfo

    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> = _isFavorite

    private val _playlists = MutableLiveData<List<Playlist>>(emptyList())
    val playlists: LiveData<List<Playlist>> = _playlists

    private val _addTrackState = SingleLiveData<AddTrackToPlaylistState>()
    val addTrackState: LiveData<AddTrackToPlaylistState> = _addTrackState

    private var serviceStateJob: Job? = null
    private var playlistsJob: Job? = null

    init {
        _trackInfo.value = currentTrack
        _isFavorite.value = currentTrack.isFavorite
        checkFavoriteStatus()
    }

    fun setAudioPlayerControl(audioPlayerControl: AudioPlayerServiceControl) {
        this.audioPlayerControl = audioPlayerControl
        serviceStateJob?.cancel()
        serviceStateJob = viewModelScope.launch {
            audioPlayerControl.getPlayerState().collect { state ->
                _playerState.postValue(state)
            }
        }
    }

    fun removeAudioPlayerControl() {
        serviceStateJob?.cancel()
        audioPlayerControl = null
    }

    fun onPlayButtonClicked() {
        when (_playerState.value) {
            is AudioPlayerState.Playing -> audioPlayerControl?.pausePlayer()
            is AudioPlayerState.Prepared, is AudioPlayerState.Paused -> audioPlayerControl?.startPlayer()
            else -> {}
        }
    }

    fun showNotificationIfPlaying() {
        if (_playerState.value is AudioPlayerState.Playing) {
            audioPlayerControl?.showForegroundNotification()
        }
    }

    fun hideNotification() {
        audioPlayerControl?.hideForegroundNotification()
    }

    private fun checkFavoriteStatus() {
        viewModelScope.launch {
            val isFavorite = favoritesInteractor.isFavoriteTrack(currentTrack.trackId)
            _isFavorite.value = isFavorite
            currentTrack = currentTrack.copy(isFavorite = isFavorite)
        }
    }

    fun onFavoriteClicked() {
        viewModelScope.launch {
            if (_isFavorite.value == true) {
                favoritesInteractor.deleteTrack(currentTrack)
                _isFavorite.value = false
                currentTrack = currentTrack.copy(isFavorite = false)
            } else {
                favoritesInteractor.addTrack(currentTrack)
                _isFavorite.value = true
                currentTrack = currentTrack.copy(isFavorite = true)
            }
        }
    }

    fun loadPlaylists() {
        playlistsJob?.cancel()
        playlistsJob = viewModelScope.launch {
            playlistsInteractor.getPlaylists().collect { playlists ->
                _playlists.postValue(playlists)
            }
        }
    }

    fun onPlaylistClicked(playlist: Playlist) {
        if (playlist.trackIds.contains(currentTrack.trackId)) {
            _addTrackState.value = AddTrackToPlaylistState.AlreadyExists(playlist.name)
        } else {
            viewModelScope.launch {
                playlistsInteractor.addTrackToPlaylist(currentTrack, playlist.playlistId)
                _addTrackState.postValue(AddTrackToPlaylistState.Added(playlist.name))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        serviceStateJob?.cancel()
        audioPlayerControl = null
        playlistsJob?.cancel()
    }
}
