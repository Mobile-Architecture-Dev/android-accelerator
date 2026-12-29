package com.androidaccelerator.p05.ch01.tags

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import androidx.core.content.withStyledAttributes
import androidx.core.view.children

/** Puts tags next to each other, and starts a new row when there's no more space. */
class FlowLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ViewGroup(context, attrs) {
    var gap = 0
        set(value) {
            field = value
            requestLayout()
        }

    init {
        context.withStyledAttributes(attrs, R.styleable.FlowLayout) {
            gap = getDimensionPixelSize(R.styleable.FlowLayout_gap, gap)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // TODO Part A: start a new row when a tag doesn't fit any more.
        //  Think of GONE, of margins, of the padding, and of UNSPECIFIED.
        measureChildren(widthMeasureSpec, heightMeasureSpec)
        val width = children.sumOf { it.measuredWidth }
        val height = children.maxOfOrNull { it.measuredHeight } ?: 0
        setMeasuredDimension(resolveSize(width, widthMeasureSpec), resolveSize(height, heightMeasureSpec))
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        // TODO Part A: the same rows as in onMeasure()
        var x = 0
        children.forEach {
            it.layout(x, 0, x + it.measuredWidth, it.measuredHeight)
            x += it.measuredWidth
        }
    }

    class LayoutParams(width: Int, height: Int) : MarginLayoutParams(width, height)
}
