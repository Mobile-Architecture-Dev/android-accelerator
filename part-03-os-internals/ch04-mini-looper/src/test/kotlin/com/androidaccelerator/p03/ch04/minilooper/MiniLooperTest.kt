package com.androidaccelerator.p03.ch04.minilooper

import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Acceptance tests for the lab, in the order of the chapter's criteria. */
class MiniLooperTest {
    @Test
    fun `1 - a second prepare on the same thread throws`() = withLooper { looper, _ ->
        assertNotNull(looper)
        assertFailsWith<IllegalStateException> { MiniLooper.prepare() }
    }

    @Test
    fun `2 - messages run in when order and ties keep arrival order`() = withLooper { looper, clock ->
        val log = mutableListOf<String>()
        val handler = MiniHandler(looper)
        handler.postDelayed({ log += "late" }, 100)
        handler.post { log += "first" }
        handler.post { log += "second" }
        looper.idle()
        assertEquals(listOf("first", "second"), log)       // "late" isn't due yet
        clock.now += 100
        looper.idle()
        assertEquals(listOf("first", "second", "late"), log)
    }

    /** Starts a looper thread on the real clock, for the tests that need actual sleeping. */
    private fun startLooperThread(): Pair<Thread, MiniLooper> {
        val ready = CompletableFuture<MiniLooper>()
        val looperThread = thread(isDaemon = true) {
            try {
                MiniLooper.prepare()
                ready.complete(MiniLooper.myLooper()!!)
            } catch (e: Throwable) {
                ready.completeExceptionally(e)
                return@thread
            }
            MiniLooper.myLooper()!!.loop()
        }
        val looper = try {
            ready.get(5, TimeUnit.SECONDS)
        } catch (e: java.util.concurrent.ExecutionException) {
            throw e.cause ?: e
        }
        return looperThread to looper
    }

    private fun awaitSleeping(t: Thread): Boolean {
        repeat(200) {
            if (t.state == Thread.State.WAITING || t.state == Thread.State.TIMED_WAITING) return true
            Thread.sleep(5)
        }
        return false
    }

    @Test
    fun `3 - an earlier message wakes a sleeping looper`() {
        val (looperThread, looper) = startLooperThread()
        val handler = MiniHandler(looper)
        handler.postDelayed({}, 500)
        assertTrue(awaitSleeping(looperThread))
        val ran = CountDownLatch(1)
        val start = System.nanoTime()
        handler.postDelayed({ ran.countDown() }, 10)
        assertTrue(ran.await(2, TimeUnit.SECONDS))
        val tookMs = (System.nanoTime() - start) / 1_000_000
        looper.quit()
        assertTrue(tookMs < 100, "took $tookMs ms")
    }

    @Test
    fun `4 - an idle looper sleeps instead of spinning`() {
        val (looperThread, looper) = startLooperThread()
        assertTrue(awaitSleeping(looperThread), "state was ${looperThread.state}")
        looper.quit()
        looperThread.join(1_000)
        assertFalse(looperThread.isAlive, "quit() should wake loop() and let it return")
    }

    @Test
    fun `5 - quit drops everything`() = withLooper { looper, _ ->
        val log = mutableListOf<String>()
        val handler = MiniHandler(looper)
        handler.post { log += "due" }
        handler.postDelayed({ log += "future" }, 100)
        looper.quit()
        looper.loop()
        assertEquals(emptyList(), log)
    }

    @Test
    fun `5 - quitSafely delivers due messages and drops future ones`() = withLooper { looper, clock ->
        val log = mutableListOf<String>()
        val handler = MiniHandler(looper)
        handler.post { log += "due" }
        handler.postDelayed({ log += "future" }, 100)
        looper.quitSafely()
        clock.now += 1_000
        looper.loop()
        assertEquals(listOf("due"), log)
    }

    @Test
    fun `6 - post returns false after quitting`() = withLooper { looper, _ ->
        looper.quit()
        assertFalse(MiniHandler(looper).post {})
    }
}
