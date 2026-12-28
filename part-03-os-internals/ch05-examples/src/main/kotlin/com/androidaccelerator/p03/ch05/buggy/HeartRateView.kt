package com.androidaccelerator.p03.ch05.buggy

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View

class HeartRateView(context: Context) : View(context) {
    var beats: List<Int> = emptyList()

    override fun onDraw(canvas: Canvas) {
        val paint = Paint().apply { color = Color.RED; strokeWidth = 4f; style = Paint.Style.STROKE }
        val path = Path()
        beats.map { height - it * height / 200f }
            .forEachIndexed { i, y -> if (i == 0) path.moveTo(0f, y) else path.lineTo(i * 4f, y) }
        canvas.drawPath(path, paint)
        canvas.drawText(String.format("%d bpm", beats.last()), 20f, 40f, paint)
        invalidate()                                  // a new picture for each frame
    }
}
