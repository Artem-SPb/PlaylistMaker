package com.artspb.playlistmaker.medialibrary.ui

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artspb.playlistmaker.medialibrary.domain.db.PlaylistsInteractor
import com.artspb.playlistmaker.util.SingleLiveData
import kotlinx.coroutines.launch

/**
 * Моя базовая ViewModel для экрана создания нового плейлиста (слой Presentation).
 *
 * Почему я сделал её `open`:
 * Чтобы `EditPlaylistViewModel` могла наследоваться от неё и переиспользовать зависимость `playlistsInteractor`,
 * а также общие состояния `isSaving` и `saveError` для безопасного сброса кнопки и показа ошибки в UI.
 */
open class CreatePlaylistViewModel(
    protected val playlistsInteractor: PlaylistsInteractor
) : ViewModel() {

    private val _playlistCreated = SingleLiveData<String>()
    val playlistCreated: LiveData<String> = _playlistCreated

    protected val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> = _isSaving

    protected val _saveError = SingleLiveData<Boolean>()
    val saveError: LiveData<Boolean> = _saveError

    fun createPlaylist(name: String, description: String, coverUriString: String?) {
        if (_isSaving.value == true) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                val savedCoverPath = if (!coverUriString.isNullOrEmpty()) {
                    playlistsInteractor.saveImageToPrivateStorage(coverUriString)
                } else {
                    null
                }
                playlistsInteractor.createPlaylist(
                    name = name.trim(),
                    description = description.trim(),
                    coverImagePath = savedCoverPath
                )
                _playlistCreated.postValue(name.trim())
            } catch (e: Exception) {
                Log.e(TAG, "Error creating playlist", e)
                _saveError.postValue(true)
            } finally {
                _isSaving.postValue(false)
            }
        }
    }

    companion object {
        private const val TAG = "CreatePlaylistViewModel"
    }
}
