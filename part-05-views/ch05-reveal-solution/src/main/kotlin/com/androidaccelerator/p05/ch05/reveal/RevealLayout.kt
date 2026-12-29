package com.androidaccelerator.p05.ch05.reveal

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import kotlin.math.abs

/** The first child is the action, the second one the front. A swipe to the left shows the action. */
class RevealLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    private val action: View get() = getChildAt(0)
    val front: View get() = getChildAt(1)

    /** 0 is closed, 1 is open. */
    val progress: Float get() = -front.translationX / action.width

    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val flingVelocity = ViewConfiguration.get(context).scaledMinimumFlingVelocity * 8
    private val tracker = VelocityTracker.obtain()
    private var downX = 0f
    private var downY = 0f
    private var startX = 0f                    // where the front was when the swipe began
    private var dragging = false
    private var tapCloses = false

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        watch(ev)
        return dragging || tapCloses
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) watch(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> if (dragging) moveTo(startX + event.x - downX)
            MotionEvent.ACTION_UP -> if (dragging) settle() else if (tapCloses) animateTo(open = false)
            MotionEvent.ACTION_CANCEL -> animateTo(open = progress > 0.5f)
        }
        return true
    }

    private fun watch(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                front.animate().cancel()                              // catch it in the middle of the flight
                tracker.clear()
                downX = event.x
                downY = event.y
                dragging = false
                tapCloses = progress > 0 && event.x < front.right + front.translationX
            }
            MotionEvent.ACTION_MOVE -> if (!dragging) {
                val dx = abs(event.x - downX)
                if (dx > slop && dx > abs(event.y - downY)) {
                    dragging = true
                    startX = front.translationX
                    downX = event.x                                   // the slop is no part of the way
                    parent.requestDisallowInterceptTouchEvent(true)
                }
            }
        }
        tracker.addMovement(event)
    }

    private fun moveTo(x: Float) {
        front.translationX = x.coerceIn(-action.width.toFloat(), 0f)  // only a property: no layout, no onDraw()
        showProgress()
    }

    private fun showProgress() {
        action.alpha = progress
        action.scaleX = 0.8f + 0.2f * progress
        action.scaleY = 0.8f + 0.2f * progress
    }

    private fun settle() {
        tracker.computeCurrentVelocity(1000)
        val velocity = tracker.xVelocity
        animateTo(open = if (abs(velocity) > flingVelocity) velocity < 0 else progress > 0.5f)
    }

    private fun animateTo(open: Boolean) {
        front.animate()
            .translationX(if (open) -action.width.toFloat() else 0f)
            .setDuration(200)
            .setInterpolator(DecelerateInterpolator())                // the finger has given it its speed already
            .setUpdateListener { showProgress() }
    }
}
