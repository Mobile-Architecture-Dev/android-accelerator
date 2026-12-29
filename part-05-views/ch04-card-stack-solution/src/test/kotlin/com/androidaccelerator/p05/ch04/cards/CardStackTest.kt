package com.androidaccelerator.p05.ch04.cards

import android.content.Context
import android.view.View.MeasureSpec.EXACTLY
import android.view.View.MeasureSpec.makeMeasureSpec
import androidx.recyclerview.widget.RecyclerView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A card is 200 px high, four are visible, and each one looks out 20 px below the one before it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CardStackTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val adapter = CardAdapter(cards = 1000, cardHeight = 200)

    private fun stack(adapter: CardAdapter = this.adapter) = RecyclerView(context).apply {
        layoutManager = CardStackLayoutManager(peek = 20, visibleCards = 4)
        this.adapter = adapter
        doLayout()
    }

    private fun RecyclerView.doLayout() {
        measure(makeMeasureSpec(600, EXACTLY), makeMeasureSpec(1200, EXACTLY))
        layout(0, 0, 600, 1200)
    }

    private fun RecyclerView.positions() = List(childCount) { getChildAdapterPosition(getChildAt(it)) }
    private fun RecyclerView.card(position: Int) = findViewHolderForAdapterPosition(position)!!.itemView

    @Test fun `only the visible cards exist`() {
        val stack = stack()
        assertTrue("${stack.childCount} children for 1000 cards", stack.childCount in 4..5)
    }

    @Test fun `the first card is drawn last, so it's on top`() {
        val positions = stack().positions()
        assertEquals(positions.sortedDescending(), positions)
        assertEquals(0, positions.last())
    }

    @Test fun `the cards behind it look out, and are smaller`() {
        val stack = stack()
        assertEquals(listOf(0, 20, 40, 60), (0..3).map { stack.card(it).top })
        val scales = (0..3).map { stack.card(it).scaleX }
        assertEquals(1f, scales[0], 0.001f)
        assertEquals("Each one is smaller than the one before", scales.sortedDescending().distinct(), scales)
    }

    @Test fun `scrolling moves the first card out, and the second one up`() {
        val stack = stack()
        stack.scrollBy(0, 100)                                       // half a card
        assertEquals(-100, stack.card(0).top)
        assertEquals("Half of the way to the front", 10, stack.card(1).top)
        stack.scrollBy(0, 100)
        assertEquals(0, stack.card(1).top)
        assertEquals(1f, stack.card(1).scaleX, 0.001f)
    }

    @Test fun `a hundred cards need only a few views`() {
        val stack = stack()
        repeat(200) { stack.scrollBy(0, 100) }
        assertEquals(100, stack.positions().last())
        assertTrue("${stack.childCount} children", stack.childCount in 4..5)
        assertTrue("${adapter.created} views were created", adapter.created <= 12)
    }

    @Test fun `the last card stays`() {
        val stack = stack(CardAdapter(cards = 3, cardHeight = 200))
        stack.scrollBy(0, 100_000)
        assertEquals(listOf(2), stack.positions().filter { stack.card(it).top >= 0 })
        stack.scrollBy(0, -100_000)
        assertEquals(0, stack.card(0).top)
    }

    @Test fun `jumping to a card`() {
        val stack = stack()
        stack.scrollToPosition(500)
        stack.doLayout()
        assertEquals(500, stack.positions().last())
        assertEquals(0, stack.card(500).top)
    }
}
