// SPDX-License-Identifier: Apache-2.0
// Aixo: flat ribbon indicator for the floating HUD. Replaces the upstream orb/bars.

package com.aixo.assistant.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.Choreographer
import android.view.View
import kotlin.math.abs
import kotlin.math.sin

/**
 * A single flat ribbon that carries the assistant state by shape and motion:
 *
 *  - rest      a slim rounded bar, breathing very slowly
 *  - listening the bar thickens and its edges ripple with the live voice level
 *  - thinking  the bar thins into a short line that travels across the pill
 *  - speaking  a slow open wave, wider than listening but calmer
 *
 * Only transform-like values are animated (path offsets, thickness, alpha), the
 * frame loop is a Choreographer callback, and nothing glows.
 */
internal class AixoRibbonView(context: Context) : View(context) {

    companion object {
        const val REST = 0
        const val LISTENING = 1
        const val THINKING = 2
        const val SPEAKING = 3
        const val STOPPED = 4

        /** Preview harness: >= 0 forces a state with synthetic levels (screenshots, QA). */
        @JvmStatic
        var previewState: Int = -1
    }

    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val path = Path()

    private var accent = 0xff007aff.toInt()
    private var state = REST
    private var phase = 0f
    private var energy = 0f
    private var running = false
    private var lastMs = 0L

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            val now = SystemClock.uptimeMillis()
            val dt = ((now - lastMs).coerceIn(4L, 34L)) / 1000f
            lastMs = now

            val preview = previewState
            if (preview >= 0) {
                state = preview
                energy = 0.45f + 0.55f * abs(sin(now / 700f))
                phase += dt * (if (state == SPEAKING) 5.2f else 3.0f)
            } else {
                val bands = VoiceLevels.bands.value
                var sum = 0f
                for (v in bands) sum += v
                val live = if (bands.size == 0) 0f else (sum / bands.size).coerceIn(0f, 1f)
                energy += (live - energy) * 0.25f
                phase += dt * (if (state == SPEAKING) 5.2f else 3.0f)
            }
            invalidate()
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun setAccentColor(color: Int) {
        accent = color
        invalidate()
    }

    fun setState(newState: Int) {
        state = newState
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        lastMs = SystemClock.uptimeMillis()
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    override fun onDetachedFromWindow() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        super.onDetachedFromWindow()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = (72 * density).toInt()
        val h = (24 * density).toInt()
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val cy = height / 2f
        if (w <= 0f) return

        val e = if (previewState >= 0) energy else energy.coerceIn(0f, 1f)
        val thickness: Float
        val amplitude: Float
        val span: Float
        val travel: Float

        when (state) {
            LISTENING -> {
                thickness = (6f + e * 7f) * density
                amplitude = (e * 4.5f) * density
                span = w
                travel = 0f
            }
            THINKING -> {
                thickness = 3.2f * density
                amplitude = 0f
                span = w * 0.42f
                travel = (0.5f + 0.5f * sin(phase * 0.55f)) * (w - span)
            }
            SPEAKING -> {
                thickness = 7.5f * density
                amplitude = (3f + e * 2.5f) * density
                span = w
                travel = 0f
            }
            STOPPED -> {
                thickness = 3f * density
                amplitude = 0f
                span = w * 0.5f
                travel = 0f
            }
            else -> {
                thickness = 5.5f * density
                amplitude = 0.6f * density
                span = w * 0.62f
                travel = (w - span) / 2f
            }
        }

        paint.color = accent
        paint.alpha = when (state) {
            STOPPED -> 130
            REST -> 200
            else -> 235
        }

        val start = if (state == THINKING) travel else 0f
        val end = start + span
        val step = 3f * density
        val waves = if (state == SPEAKING) 2.0f else 3.0f

        path.reset()
        var x = start
        var first = true
        while (x <= end) {
            val t = (x - start) / span
            val envelope = sin(t * 3.1415927f)
            val ang = t * waves * 6.2831855f + phase
            val y = cy + sin(ang) * amplitude * envelope
            if (first) {
                path.moveTo(x, y - thickness / 2f)
                first = false
            } else {
                path.lineTo(x, y - thickness / 2f)
            }
            x += step
        }
        x = end
        while (x >= start) {
            val t = (x - start) / span
            val envelope = sin(t * 3.1415927f)
            val ang = t * waves * 6.2831855f + phase
            val y = cy + sin(ang) * amplitude * envelope
            path.lineTo(x, y + thickness / 2f)
            x -= step
        }
        path.close()

        canvas.drawPath(path, paint)
    }
}
