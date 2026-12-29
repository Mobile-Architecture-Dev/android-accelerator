package com.androidaccelerator.p05.ch04.cards

import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import androidx.recyclerview.widget.RecyclerView

/** A stack of cards. The first one is on top, and the others look out from behind it. */
class CardStackLayoutManager(
    private val peek: Int,
    private val visibleCards: Int = 4,
    private val scaleStep: Float = 0.05f,
) : RecyclerView.LayoutManager() {
    private var offset = 0                 // how far the stack has been scrolled, in pixels
    private var cardHeight = 0
    private var jumpTo = RecyclerView.NO_POSITION

    override fun generateDefaultLayoutParams() = RecyclerView.LayoutParams(MATCH_PARENT, WRAP_CONTENT)

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        if (state.itemCount == 0) return removeAndRecycleAllViews(recycler)
        detachAndScrapAttachedViews(recycler)
        if (cardHeight == 0) cardHeight = heightOf(recycler)
        if (jumpTo != RecyclerView.NO_POSITION) offset = jumpTo * cardHeight
        jumpTo = RecyclerView.NO_POSITION
        offset = offset.coerceIn(0, maxOffset())      // the list may have become shorter
        fill(recycler)
    }

    override fun canScrollVertically() = true

    /** Returns what we've really used. At the end of the stack, that's less than dy. */
    override fun scrollVerticallyBy(dy: Int, recycler: RecyclerView.Recycler, state: RecyclerView.State): Int {
        if (childCount == 0) return 0
        val before = offset
        offset = (offset + dy).coerceIn(0, maxOffset())
        detachAndScrapAttachedViews(recycler)
        fill(recycler)
        return offset - before
    }

    override fun scrollToPosition(position: Int) {
        jumpTo = position
        requestLayout()
    }

    private fun maxOffset() = (itemCount - 1) * cardHeight

    /** Everything on the screen follows from the offset, and from nothing else. */
    private fun fill(recycler: RecyclerView.Recycler) {
        val first = offset / cardHeight
        val moved = offset % cardHeight
        val last = (first + visibleCards).coerceAtMost(itemCount - 1)
        for (position in last downTo first) {         // from back to front: the last child is drawn on top
            val card = recycler.getViewForPosition(position)
            addView(card)
            measureChildWithMargins(card, 0, 0)
            val depth = position - first - moved / cardHeight.toFloat()       // 0 is the front, 1 the card behind it
            place(card, top = if (depth < 0) -moved else (depth * peek).toInt(), depth = depth.coerceAtLeast(0f))
        }
        // What's still in the scrap now isn't needed any more. During a layout, RecyclerView
        // cleans up by itself. During a scroll, it's our job.
        recycler.scrapList.toList().forEach { recycler.recycleView(it.itemView) }
    }

    private fun place(card: View, top: Int, depth: Float) {
        layoutDecorated(card, 0, top, getDecoratedMeasuredWidth(card), top + getDecoratedMeasuredHeight(card))
        card.pivotY = card.height.toFloat()           // shrink towards the lower edge, or the peek disappears
        card.scaleX = 1 - depth * scaleStep
        card.scaleY = 1 - depth * scaleStep
        card.alpha = (visibleCards - depth).coerceIn(0f, 1f)                  // the last one fades in
    }

    private fun heightOf(recycler: RecyclerView.Recycler): Int {
        val card = recycler.getViewForPosition(0)
        addView(card)
        measureChildWithMargins(card, 0, 0)
        return getDecoratedMeasuredHeight(card).also { detachAndScrapView(card, recycler) }
    }
}
