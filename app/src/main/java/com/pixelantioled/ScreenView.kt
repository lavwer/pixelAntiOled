package com.pixelantioled

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.Choreographer
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View

/**
 * Полноэкранный View без каких-либо элементов интерфейса.
 * Тест: тап — следующий шаг (после последнего — выход), долгое нажатие — выход.
 * Профилактика: тап / долгое нажатие — выход.
 */
class ScreenView(
    context: Context,
    private val mode: Int,
    hz: Int,
    palette: Int,
    reverse: Boolean,
    startStep: Int
) : View(context) {

    var onExit: (() -> Unit)? = null

    private class Step(val solid: Int?, val shader: ((Int, Int) -> Shader)?)

    private val paint = Paint().apply { isDither = true }

    private val steps: List<Step> = buildSteps()
    var step: Int = startStep.coerceIn(0, steps.size - 1)
        private set

    private val colors: IntArray = run {
        val base = when (palette) {
            0 -> intArrayOf(Color.RED, Color.GREEN, Color.BLUE)
            1 -> intArrayOf(Color.RED, Color.GREEN, Color.BLUE, Color.WHITE, Color.BLACK)
            2 -> intArrayOf(Color.WHITE, Color.BLACK)
            else -> intArrayOf(
                Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN,
                Color.BLUE, Color.MAGENTA, Color.WHITE, Color.BLACK
            )
        }
        if (reverse) base.reversedArray() else base
    }

    private val intervalNs: Long = 1_000_000_000L / hz.coerceIn(1, 30)
    private var colorIndex = 0
    private var running = false
    private var lastSwitchNs = 0L

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (lastSwitchNs == 0L) lastSwitchNs = frameTimeNanos
            if (frameTimeNanos - lastSwitchNs >= intervalNs - 4_000_000L) {
                lastSwitchNs = frameTimeNanos
                colorIndex = (colorIndex + 1) % colors.size
                invalidate()
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    private val detector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onSingleTapUp(e: MotionEvent): Boolean {
                handleTap()
                return true
            }

            override fun onLongPress(e: MotionEvent) {
                onExit?.invoke()
            }
        }
    )

    init {
        isFocusable = false
        keepScreenOn = true
    }

    fun start() {
        if (mode != ModeActivity.MODE_PREVENT || running) return
        running = true
        lastSwitchNs = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    private fun handleTap() {
        if (mode == ModeActivity.MODE_TEST) {
            if (step >= steps.size - 1) {
                onExit?.invoke()
            } else {
                step++
                invalidate()
            }
        } else {
            onExit?.invoke()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return detector.onTouchEvent(event) || super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        if (mode == ModeActivity.MODE_TEST) {
            val s = steps[step]
            val solid = s.solid
            val shaderFactory = s.shader
            if (solid != null) {
                canvas.drawColor(solid)
            } else if (shaderFactory != null) {
                paint.shader = shaderFactory(width, height)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                paint.shader = null
            }
        } else {
            canvas.drawColor(colors[colorIndex % colors.size])
        }
    }

    private fun buildSteps(): List<Step> {
        val list = ArrayList<Step>()

        // Монотонные цвета
        intArrayOf(
            Color.RED, Color.GREEN, Color.BLUE, Color.WHITE, Color.BLACK,
            Color.YELLOW, Color.CYAN, Color.MAGENTA, 0xFF808080.toInt()
        ).forEach { list.add(Step(it, null)) }

        // Градиенты
        fun linear(horizontal: Boolean, from: Int, to: Int) = Step(null) { w, h ->
            if (horizontal) {
                LinearGradient(0f, 0f, w.toFloat(), 0f, from, to, Shader.TileMode.CLAMP)
            } else {
                LinearGradient(0f, 0f, 0f, h.toFloat(), from, to, Shader.TileMode.CLAMP)
            }
        }

        list.add(linear(true, Color.BLACK, Color.WHITE))
        list.add(linear(false, Color.BLACK, Color.WHITE))
        list.add(linear(true, Color.BLACK, Color.RED))
        list.add(linear(true, Color.BLACK, Color.GREEN))
        list.add(linear(true, Color.BLACK, Color.BLUE))
        list.add(Step(null) { w, _ ->
            LinearGradient(
                0f, 0f, w.toFloat(), 0f,
                intArrayOf(
                    Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN,
                    Color.BLUE, Color.MAGENTA, Color.RED
                ),
                null, Shader.TileMode.CLAMP
            )
        })
        list.add(Step(null) { w, h ->
            RadialGradient(
                w / 2f, h / 2f, maxOf(w, h) / 2f,
                Color.WHITE, Color.BLACK, Shader.TileMode.CLAMP
            )
        })
        return list
    }
}
