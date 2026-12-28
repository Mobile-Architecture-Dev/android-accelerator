package com.androidaccelerator.p03.ch04

import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class HandlerExamplesTest {
    private val mainLooper = shadowOf(Looper.getMainLooper())

    @Test
    fun `arena Q6 prints 4 2 1 3`() {
        val log = mutableListOf<Int>()
        val main = Handler(Looper.getMainLooper())
        main.post { log += 1 }
        main.postAtFrontOfQueue { log += 2 }
        main.postDelayed({ log += 3 }, 0)
        log += 4
        mainLooper.idle()
        assertEquals(listOf(4, 2, 1, 3), log)
    }

    @Test
    fun `runWhenIdle runs once`() {
        var runs = 0
        runWhenIdle { runs++ }
        mainLooper.idle()
        mainLooper.idleFor(Duration.ofSeconds(10))
        assertEquals(1, runs)
    }

    @Test
    fun `SimpleHandlerThread hands out a working looper`() {
        val worker = SimpleHandlerThread("worker").apply { start() }
        val ran = CountDownLatch(1)
        Handler(worker.getLooper()).post { ran.countDown() }
        shadowOf(worker.getLooper()).idle()
        assertTrue(ran.await(2, TimeUnit.SECONDS))
        worker.quitSafely()
    }

    private fun openThenLeave(fragment: Fragment) {
        val activity = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val manager = activity.supportFragmentManager
        manager.beginTransaction().add(android.R.id.content, fragment).commitNow()
        manager.beginTransaction().remove(fragment).commitNow()
        mainLooper.idleFor(Duration.ofSeconds(6))
    }

    @Test
    fun `buggy banner crashes when the user leaves early`() {
        assertThrows(NullPointerException::class.java) {
            openThenLeave(com.androidaccelerator.p03.ch04.buggy.PromoBannerFragment())
        }
    }

    @Test
    fun `fixed banner survives leaving early`() {
        openThenLeave(com.androidaccelerator.p03.ch04.fixed.PromoBannerFragment())
    }
}
