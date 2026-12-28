package com.androidaccelerator.p02.ch03.main

import android.os.Looper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainDispatcherTest {
    private val main = shadowOf(Looper.getMainLooper())

    @Test fun `delay on Main is a delayed message, and the main thread stays free`() {
        var done = false
        CoroutineScope(Dispatchers.Main.immediate).launch { delay(5_000); done = true }
        assertEquals(Duration.ofMillis(5_000), main.nextScheduledTaskTime - Duration.ofMillis(android.os.SystemClock.uptimeMillis()))
        main.idleFor(Duration.ofMillis(4_999))
        assertFalse(done)
        main.idleFor(Duration.ofMillis(1))
        assertTrue(done)
    }

    @Test fun `cancelling removes the message from the queue`() {
        val job = CoroutineScope(Job() + Dispatchers.Main.immediate).launch { delay(5_000) }
        assertEquals(1, pending())
        job.cancel()
        assertEquals(0, pending())
    }

    private fun pending() = if (main.nextScheduledTaskTime == Duration.ZERO) 0 else 1

    private fun orderOn(normal: CoroutineDispatcher, immediate: CoroutineDispatcher): List<String> {
        val log = mutableListOf<String>()
        val scope = CoroutineScope(Job())
        scope.launch(normal) { log += "normal" }
        scope.launch(immediate) { log += "immediate" }
        log += "caller"
        main.idle()
        return log
    }

    @Test fun `the mini dispatcher behaves like the real one`() {
        val real = orderOn(Dispatchers.Main, Dispatchers.Main.immediate)
        assertEquals(listOf("immediate", "caller", "normal"), real)
        assertEquals(real, orderOn(MiniMainDispatcher(false), MiniMainDispatcher(true)))
    }

    @Test fun `the mini dispatcher can delay`() {
        val mini = MiniMainDispatcher(immediate = true)
        var done = false
        CoroutineScope(mini).launch {
            suspendCancellableCoroutine { mini.resumeAfterDelay(1_000, it) }
            done = true
        }
        main.idleFor(Duration.ofMillis(999)); assertFalse(done)
        main.idleFor(Duration.ofMillis(1)); assertTrue(done)
    }
}
