package com.example.andloker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

/**
 * Simple "Matrix" style falling-characters background.
 */
class MatrixView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val chars = "01アイウエオカキクケコ0123456789".toCharArray()
    private val fontSize = 36f
    private val paint = Paint().apply {
        color = Color.parseColor("#00FF41")
        textSize = fontSize
        isAntiAlias = true
    }
    private val fadePaint = Paint().apply {
        color = Color.argb(40, 0, 0, 0)
    }

    private var columnCount = 0
    private var drops = IntArray(0)
    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            invalidate()
            if (running) handler.postDelayed(this, 60)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        columnCount = (w / fontSize).toInt().coerceAtLeast(1)
        drops = IntArray(columnCount) { Random.nextInt(0, 20) }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        handler.post(tick)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        running = false
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fadePaint)
        for (i in 0 until columnCount) {
            val char = chars[Random.nextInt(chars.size)]
            val x = i * fontSize
            val y = drops[i] * fontSize
            canvas.drawText(char.toString(), x, y, paint)
            if (y > height && Random.nextFloat() > 0.975f) {
                drops[i] = 0
            } else {
                drops[i] = drops[i] + 1
            }
        }
    }
}
