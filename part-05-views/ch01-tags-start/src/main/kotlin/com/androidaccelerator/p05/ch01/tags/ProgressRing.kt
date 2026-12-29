package com.androidaccelerator.p05.ch01.tags

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes

/** A ring that fills up. TODO Part B: it has four problems. */
class ProgressRing @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private var ringWidth = 6 * resources.displayMetrics.density
    private var ringColor = 0xFF1D4ED8.toInt()

    init {
        context.withStyledAttributes(attrs, R.styleable.ProgressRing) {
            ringWidth = getDimension(R.styleable.ProgressRing_ringWidth, ringWidth)
            ringColor = getColor(R.styleable.ProgressRing_ringColor, ringColor)
        }
    }

    var progress = 0f
        set(value) {
            field = value
            requestLayout()
        }

    override fun onDraw(canvas: Canvas) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = ringWidth
        paint.color = ringColor
        val oval = RectF(ringWidth / 2, ringWidth / 2, width - ringWidth / 2, height - ringWidth / 2)
        canvas.drawArc(oval, -90f, 360 * progress, false, paint)
    }
}
