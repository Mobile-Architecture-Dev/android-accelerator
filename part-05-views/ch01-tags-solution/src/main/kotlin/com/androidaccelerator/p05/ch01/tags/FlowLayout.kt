package com.androidaccelerator.p05.ch01.tags

import android.content.Context
import android.util.AttributeSet
import android.util.Size
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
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
        val limit = when (MeasureSpec.getMode(widthMeasureSpec)) {
            MeasureSpec.UNSPECIFIED -> Int.MAX_VALUE
            else -> MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        }
        children.filter { it.visibility != GONE }.forEach {
            measureChildWithMargins(it, widthMeasureSpec, 0, heightMeasureSpec, 0)
        }
        val size = placeRows(limit)
        setMeasuredDimension(
            resolveSize(size.width + paddingLeft + paddingRight, widthMeasureSpec),
            resolveSize(size.height + paddingTop + paddingBottom, heightMeasureSpec),
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        placeRows(limit = r - l - paddingLeft - paddingRight) { child, x, y ->
            child.layout(x, y, x + child.measuredWidth, y + child.measuredHeight)
        }
    }

    /** The one place that knows the rows. Measuring and laying out can't disagree. */
    private inline fun placeRows(limit: Int, place: (View, Int, Int) -> Unit = { _, _, _ -> }): Size {
        var x = 0
        var y = 0
        var rowHeight = 0
        var widest = 0
        for (child in children) {
            if (child.visibility == GONE) continue
            val lp = child.layoutParams as MarginLayoutParams
            val width = lp.leftMargin + child.measuredWidth + lp.rightMargin
            val height = lp.topMargin + child.measuredHeight + lp.bottomMargin
            if (x > 0 && x + width > limit) {           // x > 0: a tag that's too wide gets a row of its own
                x = 0
                y += rowHeight + gap
                rowHeight = 0
            }
            place(child, paddingLeft + x + lp.leftMargin, paddingTop + y + lp.topMargin)
            widest = maxOf(widest, x + width)
            rowHeight = maxOf(rowHeight, height)
            x += width + gap
        }
        return Size(widest, y + rowHeight)
    }

    override fun generateDefaultLayoutParams() = LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
    override fun generateLayoutParams(attrs: AttributeSet) = LayoutParams(context, attrs)
    override fun generateLayoutParams(p: ViewGroup.LayoutParams) = LayoutParams(p)
    override fun checkLayoutParams(p: ViewGroup.LayoutParams) = p is LayoutParams

    class LayoutParams : MarginLayoutParams {
        constructor(width: Int, height: Int) : super(width, height)
        constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
        constructor(other: ViewGroup.LayoutParams) : super(other)
    }
}
