package com.androidaccelerator.p05.ch03

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import kotlin.concurrent.thread

/** Calls [onFrame] whenever it's drawn, and counts. */
class DrawnView(context: Context, private val onFrame: () -> Unit = {}) : View(context) {
    @Volatile var draws = 0

    override fun onDraw(canvas: Canvas) {
        draws++
        canvas.drawColor(if (draws % 2 == 0) Color.LTGRAY else Color.WHITE)
        onFrame()
    }
}

/** Draws from its own thread, onto its own surface. */
class SurfaceClock(context: Context) : SurfaceView(context), SurfaceHolder.Callback {
    @Volatile var frames = 0
    @Volatile private var running = false

    init {
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        running = true
        thread(name = "SurfaceClock") {
            while (running) {
                val canvas = holder.lockCanvas() ?: break
                try {
                    canvas.drawColor(if (frames % 2 == 0) Color.BLUE else Color.GREEN)
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
                frames++
            }
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        running = false
    }
}
