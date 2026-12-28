@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07

import com.androidaccelerator.p02.ch07.s1_time.Banner
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlin.test.*
import kotlin.time.measureTime

class TimeTest {
    @Test fun `the banner disappears after 3 seconds`() = runTest {
        val banner = Banner(this)
        banner.show("Saved")
        assertNull(banner.text.value)              // launched, but not started yet

        runCurrent()
        assertEquals("Saved", banner.text.value)

        advanceTimeBy(3_000)                       // runs everything BEFORE 3,000 ms
        assertEquals("Saved", banner.text.value)

        runCurrent()                               // and now, what's due at 3,000 ms
        assertNull(banner.text.value)
    }

    @Test fun `an hour takes no time`() {
        val real = measureTime { runTest { delay(3_600_000); assertEquals(3_600_000, currentTime) } }
        println("one virtual hour took $real"); assertTrue(real.inWholeMilliseconds < 2_000)
    }

    @Test fun `advanceUntilIdle runs everything, also what comes later`() = runTest {
        val banner = Banner(this); banner.show("Saved"); advanceUntilIdle()
        assertNull(banner.text.value); assertEquals(3_000, currentTime)
    }

    @Test fun `runTest waits for its children, so join is not needed at the end`() {
        var done = false
        runTest { launch { delay(5_000); done = true } }
        assertTrue(done)
    }

    @Test fun `an endless coroutine in the background scope is fine, in the test scope it is not`() {
        runTest { backgroundScope.launch { while (true) delay(1_000) }; delay(10_000) }
        val e = assertFails { runTest(timeout = kotlin.time.Duration.parse("300ms")) { launch { awaitCancellation() } } }
        println("endless child: ${e::class.simpleName}: ${e.message}")
    }

    /** Like a ViewModel with a ticker: its scope isn't a child of the test. */
    @Test fun `advanceUntilIdle never returns, if another scope has an endless ticker`() {
        val stop = java.util.concurrent.atomic.AtomicBoolean()
        val test = Thread {
            runCatching {
                runTest(timeout = kotlin.time.Duration.parse("300ms")) {
                    CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler)).launch { while (!stop.get()) delay(1_000) }
                    advanceUntilIdle()
                }
            }
        }
        test.start(); test.join(1_500)
        assertTrue(test.isAlive)                   // the timeout of 300 ms didn't help
        stop.set(true); test.join()
    }
}
