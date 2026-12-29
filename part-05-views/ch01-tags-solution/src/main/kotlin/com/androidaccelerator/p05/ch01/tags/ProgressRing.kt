package com.androidaccelerator.p05.ch01.tags

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Parcelable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import kotlinx.parcelize.Parcelize

/** A ring that fills up. */
class ProgressRing @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6 * resources.displayMetrics.density
        color = 0xFF1D4ED8.toInt()
    }
    private val oval = RectF()

    init {
        context.withStyledAttributes(attrs, R.styleable.ProgressRing) {
            paint.strokeWidth = getDimension(R.styleable.ProgressRing_ringWidth, paint.strokeWidth)
            paint.color = getColor(R.styleable.ProgressRing_ringColor, paint.color)
        }
    }

    var progress = 0f
        set(value) {
            val limited = value.coerceIn(0f, 1f)
            if (field == limited) return
            field = limited
            invalidate()                                   // same size, new picture
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val wanted = (48 * resources.displayMetrics.density).toInt()
        val widthIsFixed = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY
        val heightIsFixed = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY
        val width = resolveSize(if (heightIsFixed) MeasureSpec.getSize(heightMeasureSpec) else wanted, widthMeasureSpec)
        val height = resolveSize(if (widthIsFixed) width else wanted, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val inset = paint.strokeWidth / 2
        oval.set(inset, inset, w - inset, h - inset)       // only when the size changes, and not in each frame
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawArc(oval, -90f, 360 * progress, false, paint)
    }

    override fun onSaveInstanceState(): Parcelable = Saved(super.onSaveInstanceState(), progress)

    override fun onRestoreInstanceState(state: Parcelable?) {
        val saved = state as? Saved ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(saved.superState)
        progress = saved.progress
    }

    @Parcelize
    internal data class Saved(val superState: Parcelable?, val progress: Float) : Parcelable
}
