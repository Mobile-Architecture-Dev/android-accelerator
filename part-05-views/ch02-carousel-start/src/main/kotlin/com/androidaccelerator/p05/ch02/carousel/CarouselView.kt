package com.androidaccelerator.p05.ch02.carousel

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View.MeasureSpec.EXACTLY
import android.view.View.MeasureSpec.makeMeasureSpec
import android.view.ViewGroup
import androidx.core.view.children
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

    private var lastX = 0f

    // TODO: this carousel is greedy. It takes every finger, whatever it wants.
    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        parent.requestDisallowInterceptTouchEvent(true)
        lastX = ev.x
        return true
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                scrollTo((scrollX + lastX - event.x).roundToInt().coerceIn(0, maxScroll), 0)
                lastX = event.x
            }
            MotionEvent.ACTION_UP -> showCard((scrollX / cardWidth.toFloat()).roundToInt())
        }
        return true
    }
}
