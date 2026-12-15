package com.artspb.playlistmaker.player.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.artspb.playlistmaker.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Мой сервис для воспроизведения аудиопревью, работающий в режимах Bound и Foreground.
 *
 * Почему я сделал именно так:
 * 1. Вся работа с `MediaPlayer` и таймером прогресса перенесена сюда, чтобы музыка продолжала играть,
 *    даже если пользователь свернул приложение на экране «Аудиоплеер».
 * 2. В `onCreate()` создаю канал уведомлений, а в `onBind()` сохраняю URL трека, исполнителя и название
 *    и возвращаю заранее созданный экземпляр `MusicServiceBinder`.
 * 3. Состояние плеера передаю наружу через `StateFlow<AudioPlayerState>`.
 * 4. Когда трек доигрывает до конца (`OnCompletionListener`), автоматически убираю foreground-уведомление
 *    и сбрасываю состояние в `Prepared` (`00:00`), даже если приложение в этот момент свёрнуто.
 * 5. В `onUnbind()` и `onTaskRemoved()` освобождаю `MediaPlayer` и скрываю уведомление, чтобы при закрытии
 *    экрана или самого приложения воспроизведение сразу прекращалось.
 */
class MusicService : Service(), AudioPlayerServiceControl {

    private val binder = MusicServiceBinder()

    private val _playerState = MutableStateFlow<AudioPlayerState>(AudioPlayerState.Default)

    private var songUrl: String = ""
    private var artistName: String = ""
    private var trackName: String = ""

    private var mediaPlayer: MediaPlayer? = null

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null

    private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

    private var lastCurrentPosition = 0
    private var positionOffset = 0

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        mediaPlayer = MediaPlayer()
    }

    override fun onBind(intent: Intent?): IBinder {
        songUrl = intent?.getStringExtra(EXTRA_SONG_URL).orEmpty()
        artistName = intent?.getStringExtra(EXTRA_ARTIST_NAME).orEmpty()
        trackName = intent?.getStringExtra(EXTRA_TRACK_NAME).orEmpty()
        initMediaPlayer()
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        releasePlayer()
        hideForegroundNotification()
        return super.onUnbind(intent)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        releasePlayer()
        hideForegroundNotification()
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        releasePlayer()
        hideForegroundNotification()
        serviceScope.cancel()
    }

    override fun getPlayerState(): StateFlow<AudioPlayerState> = _playerState.asStateFlow()

    override fun startPlayer() {
        val player = mediaPlayer ?: return
        player.start()
        _playerState.value = AudioPlayerState.Playing(getCurrentPlayerPositionFormatted())
        startTimer()
    }

    override fun pausePlayer() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        }
        timerJob?.cancel()
        _playerState.value = AudioPlayerState.Paused(getCurrentPlayerPositionFormatted())
    }

    override fun showForegroundNotification() {
        if (_playerState.value !is AudioPlayerState.Playing) return

        ServiceCompat.startForeground(
            this,
            SERVICE_NOTIFICATION_ID,
            createNotification(),
            getForegroundServiceTypeConstant()
        )
    }

    override fun hideForegroundNotification() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    private fun initMediaPlayer() {
        if (songUrl.isEmpty()) {
            _playerState.value = AudioPlayerState.Default
            return
        }

        val player = mediaPlayer ?: MediaPlayer().also { mediaPlayer = it }
        try {
            player.reset()
            player.setDataSource(songUrl)
            player.prepareAsync()
            player.setOnPreparedListener {
                resetTimerCounters()
                _playerState.value = AudioPlayerState.Prepared
            }
            player.setOnCompletionListener {
                timerJob?.cancel()
                resetTimerCounters()
                _playerState.value = AudioPlayerState.Prepared
                hideForegroundNotification()
            }
            player.setOnErrorListener { _, _, _ ->
                timerJob?.cancel()
                resetTimerCounters()
                _playerState.value = AudioPlayerState.Default
                hideForegroundNotification()
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing MediaPlayer for url=$songUrl", e)
            _playerState.value = AudioPlayerState.Default
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (mediaPlayer?.isPlaying == true) {
                delay(UPDATE_TIMER_DELAY)
                if (mediaPlayer?.isPlaying == true) {
                    _playerState.value = AudioPlayerState.Playing(getCurrentPlayerPositionFormatted())
                }
            }
        }
    }

    private fun getCurrentPlayerPositionFormatted(): String {
        val currentPosition = mediaPlayer?.currentPosition ?: 0
        if (lastCurrentPosition - currentPosition > 1000) {
            positionOffset += lastCurrentPosition - currentPosition
        }
        lastCurrentPosition = currentPosition
        val displayTime = currentPosition + positionOffset
        return dateFormat.format(displayTime)
    }

    private fun resetTimerCounters() {
        lastCurrentPosition = 0
        positionOffset = 0
    }

    private fun releasePlayer() {
        timerJob?.cancel()
        resetTimerCounters()
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            setOnPreparedListener(null)
            setOnCompletionListener(null)
            setOnErrorListener(null)
            release()
        }
        mediaPlayer = null
        _playerState.value = AudioPlayerState.Default
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        val contentText = "$artistName - $trackName"
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_library_24)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .build()
    }

    private fun getForegroundServiceTypeConstant(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
    }

    inner class MusicServiceBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }

    companion object {
        const val EXTRA_SONG_URL = "extra_song_url"
        const val EXTRA_ARTIST_NAME = "extra_artist_name"
        const val EXTRA_TRACK_NAME = "extra_track_name"

        private const val TAG = "MusicService"
        private const val NOTIFICATION_CHANNEL_ID = "music_service_channel"
        private const val SERVICE_NOTIFICATION_ID = 100
        private const val UPDATE_TIMER_DELAY = 300L
    }
}
