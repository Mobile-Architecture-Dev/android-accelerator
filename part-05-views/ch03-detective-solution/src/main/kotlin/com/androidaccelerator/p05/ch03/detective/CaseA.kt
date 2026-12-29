package com.androidaccelerator.p05.ch03.detective

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

/** A price list whose highlight moves. */
class CaseA(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 40f }
    private val prices = List(150_000) { (it * 7919L) % 100_003 }
    private var frame = 0
    private val cheapest = prices.sorted().take(30)                       // once, and not 60 times a second

    override fun onDraw(canvas: Canvas) {
        frame++
        for (row in 0 until 30) {
            paint.color = if (row == frame / 4 % 30) 0xFF1D4ED8.toInt() else 0xFF1E293B.toInt()
            canvas.drawText(cheapest[row].toString(), 40f, 80f + row * 60, paint)
        }
    }
}
