package com.artspb.playlistmaker.player.service

/**
 * Состояние аудиоплеера, которое сервис передаёт во ViewModel через `StateFlow`.
 *
 * Почему я объединил статус кнопки и текст прогресса в один sealed class:
 * Так UI всегда получает согласованное состояние за один раз — например, при завершении трека
 * (`Prepared`) кнопка сразу переключается на «Играть», а таймер сбрасывается на `00:00`.
 * `Default` и `Prepared` сделал `data object`, чтобы `StateFlow` не создавал лишние экземпляры
 * и корректно сравнивал одинаковые состояния.
 */
sealed class AudioPlayerState(
    val isPlayButtonEnabled: Boolean,
    val isPlaying: Boolean,
    val progress: String
) {
    data object Default : AudioPlayerState(false, false, DEFAULT_TIME)

    data object Prepared : AudioPlayerState(true, false, DEFAULT_TIME)

    data class Playing(val currentProgress: String) : AudioPlayerState(true, true, currentProgress)

    data class Paused(val currentProgress: String) : AudioPlayerState(true, false, currentProgress)

    companion object {
        const val DEFAULT_TIME = "00:00"
    }
}
