package com.androidaccelerator.p05.ch03.detective

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.View

/** A big photo with a progress bar on top of it. */
class CaseB(context: Context) : View(context) {
    private val paint = Paint()
    private val source = Bitmap.createBitmap(4000, 4000, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFFBFDBFE.toInt()) }
    private val target = Rect()
    private var frame = 0

    override fun onDraw(canvas: Canvas) {
        frame++
        source.setPixel(frame % source.width, 0, 0xFF1D4ED8.toInt())    // a blue line that grows, pixel by pixel
        target.set(0, 0, width, height)
        canvas.drawBitmap(source, null, target, null)
        paint.color = 0xFF1D4ED8.toInt()
        canvas.drawRect(0f, height - 40f, width * (frame % 120) / 120f, height.toFloat(), paint)
    }
}
