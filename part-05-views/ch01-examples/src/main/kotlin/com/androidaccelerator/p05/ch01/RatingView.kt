package com.androidaccelerator.p05.ch01

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Parcelable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes

/** A row of dots. Attributes, measuring, drawing and saving state, all in one small view. */
class RatingView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)          // once, and not in onDraw()
    private var dotSize = 24f * resources.displayMetrics.density
    private var dotColor = 0xFF1D4ED8.toInt()

    var rating = 0
        set(value) {
            if (field == value) return
            field = value
            invalidate()                                       // it looks different, but has the same size
        }

    var max = 5
        set(value) {
            if (field == value) return
            field = value
            requestLayout()                                    // now the size changes
            invalidate()                                       // and the picture as well
        }

    init {
        context.withStyledAttributes(attrs, R.styleable.RatingView) {
            dotSize = getDimension(R.styleable.RatingView_dotSize, dotSize)
            dotColor = getColor(R.styleable.RatingView_dotColor, dotColor)
            max = getInt(R.styleable.RatingView_max, max)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val wantedWidth = (max * dotSize).toInt() + paddingLeft + paddingRight
        val wantedHeight = dotSize.toInt() + paddingTop + paddingBottom
        setMeasuredDimension(
            resolveSize(wantedWidth, widthMeasureSpec),
            resolveSize(wantedHeight, heightMeasureSpec),
        )
    }

    override fun onDraw(canvas: Canvas) {
        val radius = dotSize * 0.4f
        for (i in 0 until max) {
            paint.color = if (i < rating) dotColor else 0xFFCBD5E1.toInt()
            canvas.drawCircle(paddingLeft + (i + 0.5f) * dotSize, paddingTop + dotSize / 2, radius, paint)
        }
    }

    override fun onSaveInstanceState(): Parcelable = SavedRating(super.onSaveInstanceState(), rating)

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is SavedRating) return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(state.superState)
        rating = state.rating
    }
}
