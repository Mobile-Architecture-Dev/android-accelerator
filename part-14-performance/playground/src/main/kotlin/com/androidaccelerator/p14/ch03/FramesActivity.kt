package com.androidaccelerator.p14.ch03

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.FrameMetrics
import android.view.View
import androidx.annotation.RequiresApi

/** `--es who cook|waiter|gpu|nobody`: who's too slow today? */
class FramesActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val who = intent.getStringExtra("who") ?: "nobody"
        setContentView(SlowView(this, who))
        val seen = ArrayList<LongArray>()
        window.addOnFrameMetricsAvailableListener({ _, m, _ ->
            seen += longArrayOf(m.uiThread(), m.renderThread(), m.getMetric(FrameMetrics.GPU_DURATION),
                m.getMetric(FrameMetrics.TOTAL_DURATION), m.getMetric(FrameMetrics.DEADLINE))
            if (seen.size == 60) {
                val median = List(5) { i -> seen.map { it[i] }.sorted()[30] / 1_000_000.0 }
                Log.i("Frames", "$who: ui %.1f, render %.1f, gpu %.1f, total %.1f, deadline %.1f".format(*median.toTypedArray()))
            }
        }, Handler(HandlerThread("metrics").apply { start() }.looper))
    }
}

fun FrameMetrics.uiThread() = listOf(FrameMetrics.INPUT_HANDLING_DURATION, FrameMetrics.ANIMATION_DURATION,
    FrameMetrics.LAYOUT_MEASURE_DURATION, FrameMetrics.DRAW_DURATION).sumOf(::getMetric)

fun FrameMetrics.renderThread() = listOf(FrameMetrics.SYNC_DURATION, FrameMetrics.COMMAND_ISSUE_DURATION,
    FrameMetrics.SWAP_BUFFERS_DURATION).sumOf(::getMetric)

class SlowView(context: Context, private val who: String) : View(context) {
    private val paint = Paint().apply { textSize = 80f; color = Color.DKGRAY }
    private var frame = 0
    private val photo by lazy { Bitmap.createBitmap(2000, 2000, Bitmap.Config.ARGB_8888) }
    private val glow by lazy { if (android.os.Build.VERSION.SDK_INT >= 33) glow() else null }

    override fun onDraw(canvas: Canvas) {
        frame++
        when (who) {
            "waiter" -> {                                    // the UI thread: we calculate while drawing
                val end = System.nanoTime() + 25_000_000
                while (System.nanoTime() < end) Math.sqrt(frame.toDouble())
            }
            "cook" -> {                                      // the RenderThread: 16 MB have to go to the GPU again
                photo.setPixel(frame % 2000, 0, Color.RED)   // 👈 one changed pixel, and the whole picture is new
                canvas.drawBitmap(photo, 0f, 0f, null)
            }
            "gpu" -> if (android.os.Build.VERSION.SDK_INT >= 33) drawGlow(canvas)
        }
        canvas.drawText("$who $frame", 60f, 300f, paint)
        invalidate()                                         // the next frame, please
    }

    @RequiresApi(33) private fun drawGlow(canvas: Canvas) {
        (glow as RuntimeShader).setFloatUniform("time", frame / 60f)
        canvas.drawPaint(Paint().apply { shader = glow as RuntimeShader })
    }

    /** Little to say for the CPU, a lot to calculate for the GPU: thousands of steps for each pixel. */
    @RequiresApi(33) private fun glow() = RuntimeShader(
        """
        uniform float time;
        half4 main(float2 p) {
            float v = 0;
            for (int i = 0; i < 3000; i++) { v += sin(p.x * 0.01 + float(i) + time) * cos(p.y * 0.01 - v); }
            return half4(0.9, 0.5 + 0.5 * sin(v), 0.4, 1);
        }
        """,
    )
}
