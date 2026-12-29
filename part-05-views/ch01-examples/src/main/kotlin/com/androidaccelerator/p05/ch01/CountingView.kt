package com.androidaccelerator.p05.ch01

import android.content.Context
import android.graphics.Canvas
import android.view.View

/** Writes down what its parent and the system ask of it. */
class CountingView(context: Context, private val contentWidth: Int = 100, private val contentHeight: Int = 40) : View(context) {
    var measures = 0
    var layouts = 0
    var draws = 0
    val specs = mutableListOf<String>()

    fun reset() {
        measures = 0
        layouts = 0
        draws = 0
        specs.clear()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        measures++
        specs += "${short(widthMeasureSpec)} x ${short(heightMeasureSpec)}"
        setMeasuredDimension(
            resolveSize(contentWidth, widthMeasureSpec),
            resolveSize(contentHeight, heightMeasureSpec),
        )
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        layouts++
    }

    override fun onDraw(canvas: Canvas) {
        draws++
    }

    companion object {
        fun short(spec: Int): String = when (MeasureSpec.getMode(spec)) {
            MeasureSpec.EXACTLY -> "EXACTLY ${MeasureSpec.getSize(spec)}"
            MeasureSpec.AT_MOST -> "AT_MOST ${MeasureSpec.getSize(spec)}"
            else -> "UNSPECIFIED"
        }
    }
}
