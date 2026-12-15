package com.artspb.playlistmaker.player.service

import kotlinx.coroutines.flow.StateFlow

/**
 * Интерфейс для взаимодействия `MediaViewModel` с `MusicService` после привязки сервиса.
 *
 * Почему я выделил его отдельно:
 * Чтобы ViewModel не зависела напрямую от Android-класса `MusicService`, а общалась с ним
 * через понятный контракт: управление воспроизведением, подписка на `StateFlow` состояния
 * и управление foreground-уведомлением.
 */
interface AudioPlayerServiceControl {
    fun getPlayerState(): StateFlow<AudioPlayerState>
    fun startPlayer()
    fun pausePlayer()
    fun showForegroundNotification()
    fun hideForegroundNotification()
}
