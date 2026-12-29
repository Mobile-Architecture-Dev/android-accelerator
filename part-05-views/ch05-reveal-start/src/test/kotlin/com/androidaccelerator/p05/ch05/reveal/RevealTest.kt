package com.androidaccelerator.p05.ch05.reveal

import android.os.Looper
import android.view.MotionEvent
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_UP
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

/** The screen is 400 px wide. "Pay" is 100 px wide. The first card goes from y = 0 to 100. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
class RevealTest {
    private lateinit var activity: BillsActivity
    private lateinit var card: RevealLayout

    @Before fun open() {
        activity = Robolectric.buildActivity(BillsActivity::class.java).setup().get()
        card = activity.cards[0]
        waitForAnimations()
    }

    private fun waitForAnimations() = shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS)

    private fun drag(from: Pair<Float, Float>, to: Pair<Float, Float>, stepMs: Long = 50, lift: Boolean = true) {
        var now = 1000L
        fun send(action: Int, x: Float, y: Float) {
            val event = MotionEvent.obtain(1000L, now, action, x, y, 0)
            activity.page.dispatchTouchEvent(event)
            event.recycle()
        }
        send(ACTION_DOWN, from.first, from.second)
        for (i in 1..10) {
            now += stepMs
            send(ACTION_MOVE, from.first + (to.first - from.first) * i / 10, from.second + (to.second - from.second) * i / 10)
        }
        if (lift) {
            send(ACTION_UP, to.first, to.second)
            waitForAnimations()
        }
    }

    @Test fun `the front follows the finger, and not further than the button`() {
        drag(300f to 50f, 250f to 50f, lift = false)
        assertTrue("The front is at ${card.front.translationX}", card.front.translationX in -50f..-30f)
    }

    @Test fun `it stops at the width of the button`() {
        drag(390f to 50f, 10f to 50f, lift = false)
        assertEquals(-100f, card.front.translationX, 0.1f)
        assertEquals(1f, card.progress, 0.01f)
    }

    @Test fun `more than half opens it`() {
        drag(300f to 50f, 210f to 50f)
        assertEquals(-100f, card.front.translationX, 0.1f)
    }

    @Test fun `less than half closes it again`() {
        drag(300f to 50f, 265f to 50f)
        assertEquals(0f, card.front.translationX, 0.1f)
    }

    @Test fun `a short, quick swipe opens it as well`() {
        drag(300f to 50f, 260f to 50f, stepMs = 3)
        assertEquals(-100f, card.front.translationX, 0.1f)
    }

    @Test fun `a tap on an open card closes it, and opens nothing`() {
        drag(300f to 50f, 200f to 50f)
        drag(50f to 50f, 50f to 50f)
        assertEquals(0f, card.front.translationX, 0.1f)
        assertEquals(emptyList<Int>(), activity.opened)
    }

    @Test fun `the button behind it works`() {
        drag(300f to 50f, 200f to 50f)
        drag(350f to 50f, 350f to 50f)
        assertEquals(listOf(0), activity.paid)
    }

    @Test fun `a tap on a closed card opens the bill`() {
        drag(50f to 50f, 50f to 50f)
        assertEquals(listOf(0), activity.opened)
    }

    @Test fun `up and down belongs to the page`() {
        drag(200f to 90f, 190f to 5f, lift = false)
        assertTrue(activity.page.scrollY > 30)
        assertEquals(0f, card.front.translationX, 0.1f)
    }
}
