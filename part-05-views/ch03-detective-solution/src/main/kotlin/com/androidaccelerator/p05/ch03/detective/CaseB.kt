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
    private var photo: Bitmap? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w > 0 && h > 0) photo = Bitmap.createScaledBitmap(source, w, h, true)   // as large as the view, and only once
    }

    override fun onDraw(canvas: Canvas) {
        frame++
        target.set(0, 0, width, height)
        photo?.let { canvas.drawBitmap(it, null, target, null) }       // nobody changes it, so it stays on the GPU
        paint.color = 0xFF1D4ED8.toInt()
        canvas.drawRect(0f, 0f, width * (frame % 4000) / 4000f, 4f, paint)       // the line is drawn on top
        paint.color = 0xFF1D4ED8.toInt()
        canvas.drawRect(0f, height - 40f, width * (frame % 120) / 120f, height.toFloat(), paint)
    }
}
