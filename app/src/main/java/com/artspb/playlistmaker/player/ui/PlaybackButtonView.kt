package com.artspb.playlistmaker.player.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.annotation.AttrRes
import androidx.annotation.StyleRes
import androidx.core.graphics.drawable.toBitmap
import com.artspb.playlistmaker.R

/**
 * Моя кастомная кнопка управления воспроизведением на экране «Аудиоплеер» (слой UI).
 *
 * Почему я сделал именно так:
 * 1. Изображения для состояний «Играть» и «Пауза» передаются через XML-атрибуты `playImageResId` и `pauseImageResId`
 *    и сразу преобразуются в `Bitmap`, поэтому светлая и тёмная темы подхватываются автоматически из ресурсов.
 * 2. Прямоугольник `imageRect` пересчитывается в `onSizeChanged()`, а в `onDraw()` не создаётся никаких новых объектов.
 * 3. В `onTouchEvent()` обрабатываю `ACTION_DOWN` и `ACTION_UP`: когда пользователь отпускает палец,
 *    кнопка переключает состояние на противоположное и вызывает `performClick()` для запуска или паузы плеера.
 * 4. Добавил публичный метод `setPlayingState()`, чтобы фрагмент по данным из ViewModel мог вернуть кнопку
 *    в состояние «Играть», когда трек доиграл до конца или приложение свернули.
 */
class PlaybackButtonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = 0,
    @StyleRes defStyleRes: Int = 0,
) : View(context, attrs, defStyleAttr, defStyleRes) {

    private var playBitmap: Bitmap? = null
    private var pauseBitmap: Bitmap? = null
    private var imageRect = RectF(0f, 0f, 0f, 0f)

    private var isPlaying = false

    init {
        context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.PlaybackButtonView,
            defStyleAttr,
            defStyleRes
        ).apply {
            try {
                playBitmap = getDrawable(R.styleable.PlaybackButtonView_playImageResId)?.toBitmap()
                pauseBitmap = getDrawable(R.styleable.PlaybackButtonView_pauseImageResId)?.toBitmap()
            } finally {
                recycle()
            }
        }
    }

    fun setPlayingState(isPlaying: Boolean) {
        if (this.isPlaying != isPlaying) {
            this.isPlaying = isPlaying
            invalidate()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        imageRect.set(0f, 0f, w.toFloat(), h.toFloat())
    }

    override fun onDraw(canvas: Canvas) {
        val currentBitmap = if (isPlaying) pauseBitmap else playBitmap
        currentBitmap?.let { bitmap ->
            canvas.drawBitmap(bitmap, null, imageRect, null)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                return true
            }
            MotionEvent.ACTION_UP -> {
                isPlaying = !isPlaying
                invalidate()
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
