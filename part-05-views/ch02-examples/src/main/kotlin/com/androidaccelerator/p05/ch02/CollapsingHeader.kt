package com.androidaccelerator.p05.ch02

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.NestedScrollingParent3
import androidx.core.view.NestedScrollingParentHelper
import androidx.core.view.ViewCompat

/** The first child is a header, the second one a list. The header leaves before the list scrolls. */
class CollapsingHeader(context: Context) : FrameLayout(context), NestedScrollingParent3 {
    private val helper = NestedScrollingParentHelper(this)
    private val header get() = getChildAt(0)
    private val list get() = getChildAt(1)

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        header.layout(0, 0, width, header.measuredHeight)
        list.layout(0, header.measuredHeight, width, header.measuredHeight + height)
    }

    override fun onStartNestedScroll(child: View, target: View, axes: Int, type: Int) =
        axes and ViewCompat.SCROLL_AXIS_VERTICAL != 0

    override fun onNestedScrollAccepted(child: View, target: View, axes: Int, type: Int) =
        helper.onNestedScrollAccepted(child, target, axes, type)

    override fun onStopNestedScroll(target: View, type: Int) = helper.onStopNestedScroll(target, type)

    /** Before the list scrolls: going down the page, we take what the header still has. */
    override fun onNestedPreScroll(target: View, dx: Int, dy: Int, consumed: IntArray, type: Int) {
        if (dy > 0) consumed[1] = moveHeader(dy)
    }

    /** After the list has scrolled: going up, we take what the list has left over. */
    override fun onNestedScroll(target: View, dxConsumed: Int, dyConsumed: Int, dxUnconsumed: Int, dyUnconsumed: Int, type: Int, consumed: IntArray) {
        if (dyUnconsumed < 0) consumed[1] += moveHeader(dyUnconsumed)
    }

    override fun onNestedScroll(target: View, dxConsumed: Int, dyConsumed: Int, dxUnconsumed: Int, dyUnconsumed: Int, type: Int) =
        onNestedScroll(target, dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, type, IntArray(2))

    private fun moveHeader(dy: Int): Int {
        val before = scrollY
        scrollTo(0, (scrollY + dy).coerceIn(0, header.height))
        return scrollY - before
    }
}
