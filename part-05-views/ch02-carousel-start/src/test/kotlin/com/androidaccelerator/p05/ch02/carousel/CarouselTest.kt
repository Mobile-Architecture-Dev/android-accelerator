package com.androidaccelerator.p05.ch02.carousel

import android.os.Looper
import android.view.MotionEvent
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_UP
import android.widget.ScrollView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
class CarouselTest {
    private lateinit var activity: ShopActivity
    private lateinit var page: ScrollView
    private lateinit var carousel: CarouselView
    private var now = 1000L

    @Before fun open() {
        activity = Robolectric.buildActivity(ShopActivity::class.java).setup().get()
        page = activity.page
        carousel = activity.carousel
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun send(action: Int, x: Float, y: Float) {
        val event = MotionEvent.obtain(1000L, now, action, x, y, 0)
        page.dispatchTouchEvent(event)
        event.recycle()
    }

    /** One finger that visits all the points, with 10 steps of 16 ms between two of them. */
    private fun drag(vararg points: Pair<Float, Float>, lift: Boolean = true, stepMs: Long = 16) {
        now = 1000L
        send(ACTION_DOWN, points[0].first, points[0].second)
        for ((from, to) in points.toList().zipWithNext()) {
            for (i in 1..10) {
                now += stepMs
                send(ACTION_MOVE, from.first + (to.first - from.first) * i / 10, from.second + (to.second - from.second) * i / 10)
            }
        }
        if (lift) send(ACTION_UP, points.last().first, points.last().second)
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test fun `a vertical drag that starts on the carousel scrolls the page`() {
        drag(200f to 250f, 205f to 50f, lift = false)
        assertTrue("The page moved ${page.scrollY} px", page.scrollY > 100)
        assertEquals("The carousel stays", 0, carousel.scrollX)
    }

    @Test fun `a horizontal drag moves the cards, and not the page`() {
        drag(300f to 200f, 150f to 205f, lift = false)
        assertTrue("The carousel moved ${carousel.scrollX} px", carousel.scrollX > 80)
        assertEquals(0, page.scrollY)
    }

    @Test fun `once it is a swipe, the finger may wander`() {
        drag(300f to 200f, 200f to 200f, 190f to 20f, lift = false)
        assertEquals("The page must not steal the swipe any more", 0, page.scrollY)
        assertTrue(carousel.scrollX > 50)
    }

    @Test fun `a tap opens the card`() {
        drag(100f to 200f, 102f to 201f)
        assertEquals(listOf(0), activity.opened)
    }

    @Test fun `a swipe opens nothing`() {
        drag(250f to 200f, 60f to 200f)
        assertEquals(emptyList<Int>(), activity.opened)
    }

    @Test fun `a short, quick swipe goes to the next card`() {
        drag(200f to 200f, 140f to 200f, stepMs = 4)                      // 60 px in 40 ms
        assertEquals(1, carousel.currentCard)
    }

    @Test fun `a short, slow one goes back`() {
        drag(200f to 200f, 140f to 200f, stepMs = 100)                    // 60 px in a second
        assertEquals(0, carousel.currentCard)
    }
}
