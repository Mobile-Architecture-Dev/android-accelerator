package com.androidaccelerator.p03.ch05.fixed

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View

class HeartRateView(context: Context) : View(context) {
    private val paint = Paint().apply { color = Color.RED; strokeWidth = 4f; style = Paint.Style.STROKE }
    private val path = Path()
    private var label = ""

    var beats = IntArray(0)
        set(value) {
            field = value
            label = if (value.isEmpty()) "" else "${value.last()} bpm"
            invalidate()                              // only when there's something new
        }

    override fun onDraw(canvas: Canvas) {
        path.rewind()
        for (i in beats.indices) {
            val y = height - beats[i] * height / 200f
            if (i == 0) path.moveTo(0f, y) else path.lineTo(i * 4f, y)
        }
        canvas.drawPath(path, paint)
        canvas.drawText(label, 20f, 40f, paint)
    }
}
