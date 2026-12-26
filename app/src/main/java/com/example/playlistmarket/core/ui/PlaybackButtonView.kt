package com.example.playlistmarket.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import androidx.annotation.AttrRes
import androidx.annotation.StyleRes
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.example.playlistmarket.R
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.times


class PlaybackButtonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = 0,
    @StyleRes defStyleRes: Int = 0,
): View(context, attrs, defStyleAttr, defStyleRes) {

    private var playBitmap: Bitmap? = null
    private var pauseBitmap: Bitmap? = null

    var state: State = State.PAUSE
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    enum class State(val attrValue: Int) {
        PLAY(0),
        PAUSE(1);

        companion object {
            fun fromAttr(value: Int): State =
                entries.firstOrNull{ it.attrValue == value } ?: PLAY

        }
    }

    private val imgRect = RectF()

    init {
        context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.PlaybackButtonView,
            defStyleAttr,
            defStyleRes
        ).apply {
            try {
                playBitmap = getDrawable(R.styleable.PlaybackButtonView_playIcon)?.toBitmap()
                pauseBitmap = getDrawable(R.styleable.PlaybackButtonView_pauseIcon)?.toBitmap()
                state = State.fromAttr(
                    getInt(R.styleable.PlaybackButtonView_state, State.PAUSE.attrValue)
                )
            } finally {
                recycle()
            }
        }
    }


    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val size = min(measuredWidth, measuredHeight)
        setMeasuredDimension(size, size)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        imgRect.set(0f, 0f, measuredWidth.toFloat(), measuredHeight.toFloat())
    }

    override fun onDraw(canvas: Canvas) {
        val currentBitmap = when (state) {
            State.PLAY -> playBitmap
            State.PAUSE -> pauseBitmap
        }
        currentBitmap?.let {
            canvas.drawBitmap(currentBitmap, null, imgRect, null)
        }
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        val handledByListener =  super.performClick()
        if (!handledByListener) {
            changeState()
        }
        return true
    }

    fun changeState() {
        state = if (state == State.PLAY) State.PAUSE else  State.PLAY
    }


}