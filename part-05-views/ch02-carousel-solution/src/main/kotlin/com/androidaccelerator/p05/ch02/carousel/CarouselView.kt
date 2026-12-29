package com.androidaccelerator.p05.ch02.carousel

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View.MeasureSpec.EXACTLY
import android.view.View.MeasureSpec.makeMeasureSpec
import android.view.ViewConfiguration
import android.view.ViewGroup
import androidx.core.view.children
import kotlin.math.abs
import kotlin.math.roundToInt

/** Cards next to each other. Each one takes 80 % of the width. */
class CarouselView(context: Context) : ViewGroup(context) {
    private val cardWidth get() = (width * 0.8f).roundToInt()
    private val maxScroll get() = (cardWidth * childCount - width).coerceAtLeast(0)

    /** The card that's in front after the finger is gone. */
    var currentCard = 0
        private set

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(width, height)
        val cardSpec = makeMeasureSpec((width * 0.8f).roundToInt(), EXACTLY)
        children.forEach { it.measure(cardSpec, makeMeasureSpec(height, EXACTLY)) }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        children.forEachIndexed { i, card -> card.layout(i * cardWidth, 0, (i + 1) * cardWidth, b - t) }
    }

    private fun showCard(index: Int) {
        currentCard = index.coerceIn(0, childCount - 1)
        scrollTo((currentCard * cardWidth).coerceAtMost(maxScroll), 0)
    }

    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val flingVelocity = ViewConfiguration.get(context).scaledMinimumFlingVelocity * 8
    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var dragging = false
    private var tracker: VelocityTracker? = null

    /** Called as long as a card holds the gesture. We watch, and only take it if it's a swipe. */
    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        watch(ev)
        return dragging
    }

    /** Called if no card wants the gesture, or if we've taken it. */
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) watch(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> if (dragging) {
                scrollTo((scrollX + lastX - event.x).roundToInt().coerceIn(0, maxScroll), 0)
                lastX = event.x
            }
            MotionEvent.ACTION_UP -> { if (dragging) settle(); release() }
            MotionEvent.ACTION_CANCEL -> { showCard(currentCard); release() }
        }
        return true
    }

    private fun watch(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                dragging = false
                tracker = (tracker ?: VelocityTracker.obtain()).apply { clear() }
            }
            MotionEvent.ACTION_MOVE -> if (!dragging) {
                val dx = abs(event.x - downX)
                val dy = abs(event.y - downY)
                if (dx > slop && dx > dy) {                               // far enough, and more sideways than down
                    dragging = true
                    lastX = event.x                                       // no jump by the slop
                    parent.requestDisallowInterceptTouchEvent(true)       // from now on, it's ours
                }
            }
        }
        tracker?.addMovement(event)
    }

    private fun settle() {
        val velocity = tracker?.run { computeCurrentVelocity(1000); xVelocity } ?: 0f
        val nearest = (scrollX / cardWidth.toFloat()).roundToInt()
        showCard(
            when {
                velocity < -flingVelocity -> currentCard + 1
                velocity > flingVelocity -> currentCard - 1
                else -> nearest
            },
        )
    }

    private fun release() {
        dragging = false
        tracker?.recycle()
        tracker = null
    }
}
