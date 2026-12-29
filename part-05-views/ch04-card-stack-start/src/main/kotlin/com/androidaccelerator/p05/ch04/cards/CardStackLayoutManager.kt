package com.androidaccelerator.p05.ch04.cards

import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import androidx.recyclerview.widget.RecyclerView

/** A stack of cards. The first one is on top, and the others look out from behind it. */
class CardStackLayoutManager(
    private val peek: Int,
    private val visibleCards: Int = 4,
) : RecyclerView.LayoutManager() {

    override fun generateDefaultLayoutParams() = RecyclerView.LayoutParams(MATCH_PARENT, WRAP_CONTENT)

    // TODO: this one asks for ALL cards, puts them on top of each other, and can't scroll.
    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        detachAndScrapAttachedViews(recycler)
        for (position in 0 until itemCount) {
            val card = recycler.getViewForPosition(position)
            addView(card)
            measureChildWithMargins(card, 0, 0)
            val top = position * peek
            layoutDecorated(card, 0, top, getDecoratedMeasuredWidth(card), top + getDecoratedMeasuredHeight(card))
        }
    }
}
