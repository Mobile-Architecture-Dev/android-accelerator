package com.androidaccelerator.p05.ch03.detective

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Handler
import android.os.HandlerThread
import android.view.View

/** A chart that gets new points all the time. */
class CaseC(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D4ED8.toInt(); strokeWidth = 6f }
    private var points = List(50) { it }
    private var frame = 0
    private var message = 0
    private var parser: HandlerThread? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val thread = HandlerThread("parser").apply { start() }
        parser = thread
        val handler = Handler(thread.looper)
        val receive = object : Runnable {
            override fun run() {
                val parsed = parse(message++)                          // here, nobody is waiting for a frame
                post { points = parsed }                               // only the result goes to the Main Thread
                handler.postDelayed(this, 5)
            }
        }
        handler.post(receive)
    }

    override fun onDetachedFromWindow() {
        parser?.quitSafely()
        parser = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        frame++
        val step = width / points.size.toFloat()
        points.forEachIndexed { i, value -> canvas.drawCircle(i * step, 200f + (value * 37 + frame) % 800, 8f, paint) }
    }

    /** Stands for parsing a message from the server. It takes 40 ms. */
    private fun parse(message: Int): List<Int> {
        val end = System.nanoTime() + 40_000_000
        while (System.nanoTime() < end) Unit
        return List(50) { it + message }
    }
}
