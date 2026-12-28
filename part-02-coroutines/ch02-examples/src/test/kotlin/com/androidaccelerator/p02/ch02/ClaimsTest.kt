@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch02

import com.androidaccelerator.p02.ch02.s1_jobs.syncAll
import com.androidaccelerator.p02.ch02.s2_cooperative.checksum
import com.androidaccelerator.p02.ch02.s2_cooperative.checksumDeaf
import com.androidaccelerator.p02.ch02.s3_cancellation.Door
import com.androidaccelerator.p02.ch02.s3_cancellation.deliver
import com.androidaccelerator.p02.ch02.s3_cancellation.deliverBuggy
import com.androidaccelerator.p02.ch02.s3_cancellation.nearby
import com.androidaccelerator.p02.ch02.s3_cancellation.nearbyOrThrow
import com.androidaccelerator.p02.ch02.s3_cancellation.resultOf
import com.androidaccelerator.p02.ch02.s4_propagation.asyncCaught
import com.androidaccelerator.p02.ch02.s4_propagation.asyncInScope
import com.androidaccelerator.p02.ch02.s4_propagation.loadInside
import com.androidaccelerator.p02.ch02.s4_propagation.loadOutside
import com.androidaccelerator.p02.ch02.s5_supervisor.Feed
import com.androidaccelerator.p02.ch02.s5_supervisor.FeedLoader
import com.androidaccelerator.p02.ch02.s5_supervisor.sync
import com.androidaccelerator.p02.ch02.s5_supervisor.syncDetached
import com.androidaccelerator.p02.ch02.s6_handler.onChild
import com.androidaccelerator.p02.ch02.s6_handler.onRoot
import com.androidaccelerator.p02.ch02.s6_handler.reporter
import com.androidaccelerator.p02.ch02.s6_handler.underSupervisor
import com.androidaccelerator.p02.ch02.s7_scopes.DraftRepository
import com.androidaccelerator.p02.ch02.s7_scopes.createAppScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import com.androidaccelerator.p02.ch02.s3_cancellation.buggy.Poller as BuggyPoller
import com.androidaccelerator.p02.ch02.s3_cancellation.fixed.Poller as FixedPoller

class ClaimsTest {
    private val crashes = mutableListOf<String>()

    /** Like viewModelScope, but uncaught exceptions go to [crashes] instead of ending the app. */
    private fun TestScope.screenScope(job: Job = SupervisorJob()) = CoroutineScope(
        job + StandardTestDispatcher(testScheduler) + CoroutineExceptionHandler { _, e -> crashes += e.message.orEmpty() },
    )

    // 2.2.1
    @Test fun `a parent waits for all its descendants`() = runTest {
        val log = mutableListOf<String>()
        val job = syncAll(log)
        delay(200)
        assertFalse(job.isCompleted)
        job.join()
        assertEquals(300, currentTime)
        assertEquals(listOf("parent: my own code is done", "gallery: my own code is done", "contacts", "photos"), log)
    }

    @Test fun `cancelling the parent cancels everybody below`() = runTest {
        val log = mutableListOf<String>()
        val job = syncAll(log)
        delay(200)
        job.cancelAndJoin()
        advanceUntilIdle()
        assertFalse("photos" in log)
    }

    @Test fun `cancelling a child does not touch parent and siblings`() = runTest {
        lateinit var child: Job
        val log = mutableListOf<String>()
        val parent = launch {
            child = launch { awaitCancellation() }
            launch { delay(100); log += "sibling" }
        }
        runCurrent()
        child.cancel()
        parent.join()
        assertEquals(listOf("sibling"), log)
        assertFalse(parent.isCancelled)
    }

    // 2.2.2
    private fun blocksReadAfterCancel(work: suspend (Sequence<ByteArray>) -> Int): Int = runBlocking {
        val read = AtomicInteger()
        lateinit var job: Job
        val blocks = generateSequence { ByteArray(8).also { if (read.incrementAndGet() == 10) job.cancel() } }.take(1_000)
        job = launch(Dispatchers.Default, start = kotlinx.coroutines.CoroutineStart.LAZY) { work(blocks) }
        job.join()
        read.get()
    }

    @Test fun `a loop that never asks runs to the end`() {
        assertEquals(1_000, blocksReadAfterCancel(::checksumDeaf))
        assertEquals(10, blocksReadAfterCancel(::checksum))
    }

    // 2.2.3
    @Test fun `the buggy poller spins after it was cancelled`() = runBlocking {
        val lines = AtomicInteger()
        val stop = AtomicInteger()
        val running = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })
        val poller = BuggyPoller(running) {
            lines.incrementAndGet()
            if (stop.get() == 1) throw Error("end of the experiment")
        }.start { }
        delay(100)
        assertEquals(0, lines.get())
        running.cancel()
        delay(300)
        println("log lines in 300 ms after the cancellation: ${lines.get()}")
        assertTrue(lines.get() > 1_000)
        assertFalse(poller.isCompleted)
        stop.set(1)
        poller.join()
    }

    @Test fun `the fixed poller survives an IOException and stops when cancelled`() = runTest {
        val log = mutableListOf<String>()
        val scope = screenScope()
        val job = FixedPoller(scope) { log += it }.start { throw IOException("offline") }
        delay(11_000)
        assertEquals(2, log.size)
        scope.cancel()
        advanceUntilIdle()
        assertTrue(job.isCompleted)
        assertEquals(2, log.size)
    }

    @Test fun `runCatching swallows the cancellation, resultOf does not`() = runTest {
        val log = mutableListOf<String>()
        val first = launch { runCatching { awaitCancellation() }; log += "runCatching went on" }
        val second = launch { resultOf { awaitCancellation() }; log += "resultOf went on" }
        runCurrent()
        first.cancel(); second.cancel()
        advanceUntilIdle()
        assertEquals(listOf("runCatching went on"), log)
        val timeout = resultOf { withTimeout(10) { awaitCancellation() } }
        assertIs<TimeoutCancellationException>(timeout.exceptionOrNull())
    }

    private class SlowDoor : Door {
        var isOpen = false
        override suspend fun open() { delay(10); isOpen = true }
        override suspend fun close() { delay(10); isOpen = false }
    }

    @Test fun `cleanup that suspends needs NonCancellable`() = runTest {
        for ((run, staysOpen) in listOf(::deliverBuggy to true, ::deliver to false)) {
            val door = SlowDoor()
            val job = launch { run(door) { awaitCancellation() } }
            delay(100)
            job.cancelAndJoin()
            assertEquals(staysOpen, door.isOpen)
        }
    }

    @Test fun `an uncaught timeout ends the coroutine without a sound`() = runTest {
        var reached = false
        val job = screenScope().launch { nearbyOrThrow { awaitCancellation() }; reached = true }
        job.join()
        assertFalse(reached)
        assertEquals(emptyList(), crashes)
        assertTrue(job.isCancelled)
        assertEquals(emptyList(), nearby { awaitCancellation() })
    }

    // 2.2.4
    private val offline: suspend () -> String = { delay(10); throw IOException("no network") }

    @Test fun `try around launch catches nothing`() = runTest {
        val shown = mutableListOf<String>()
        screenScope().loadOutside(offline) { shown += it }
        advanceUntilIdle()
        assertEquals(emptyList(), shown)
        assertEquals(listOf("no network"), crashes)
    }

    @Test fun `try inside launch works`() = runTest {
        val shown = mutableListOf<String>()
        screenScope().loadInside(offline) { shown += it }
        advanceUntilIdle()
        assertEquals(listOf("offline"), shown)
        assertEquals(emptyList(), crashes)
    }

    @Test fun `a caught await still crashes, a coroutineScope around it helps`() = runTest {
        val shown = mutableListOf<String>()
        screenScope().asyncCaught(offline) { shown += it }
        advanceUntilIdle()
        println("asyncCaught shows $shown")
        assertEquals(listOf("no network"), crashes)
        crashes.clear(); shown.clear()
        screenScope().asyncInScope(offline) { shown += it }
        advanceUntilIdle()
        assertEquals(listOf("offline"), shown)
        assertEquals(emptyList(), crashes)
    }

    @Test fun `a root async without await fails in silence`() = runTest {
        val deferred = screenScope().async { offline() }
        advanceUntilIdle()
        assertTrue(deferred.isCancelled)
        assertEquals(emptyList(), crashes)
        assertFailsWith<IOException> { deferred.await() }
    }

    @Test fun `with a plain Job, one failure ends the whole scope`() = runTest {
        val scope = screenScope(Job())
        scope.launch { error("boom") }
        advanceUntilIdle()
        var ran = false
        scope.launch { ran = true }
        advanceUntilIdle()
        assertFalse(ran)
        val supervised = screenScope()
        supervised.launch { error("boom") }
        advanceUntilIdle()
        supervised.launch { ran = true }
        advanceUntilIdle()
        assertTrue(ran)
    }

    // 2.2.5
    @Test fun `coroutineScope is all or nothing, supervisorScope keeps what works`() = runTest {
        var postsCancelled = false
        val posts: suspend () -> List<String> = {
            try { delay(100); listOf("Hello") } catch (e: kotlinx.coroutines.CancellationException) { postsCancelled = true; throw e }
        }
        val loader = FeedLoader(posts, ads = { delay(10); throw IOException("no ads") })
        assertFailsWith<IOException> { loader.loadBoth() }
        assertTrue(postsCancelled)
        assertEquals(10, currentTime)
        assertEquals(Feed(listOf("Hello"), null), loader.loadWhatWorks())
    }

    @Test fun `launch with a SupervisorJob does neither job`() = runTest {
        val log = mutableListOf<String>()
        val scope = screenScope()
        scope.syncDetached(a = { delay(10); error("A failed") }, b = { delay(100); log += "B" })
        advanceUntilIdle()
        assertEquals(emptyList(), log)                          // B was cancelled anyway

        scope.syncDetached(a = { }, b = { delay(100); log += "B after close" })
        runCurrent()
        scope.cancel()
        advanceUntilIdle()
        assertEquals(listOf("B after close"), log)              // and the scope can't stop it

        crashes.clear(); log.clear()
        screenScope().sync(a = { delay(10); error("A failed") }, b = { delay(100); log += "B" })
        advanceUntilIdle()
        assertEquals(listOf("B"), log)
        assertEquals(listOf("A failed"), crashes)               // the failure still needs a handler
    }

    // 2.2.6
    @Test fun `the handler is asked at the root and directly under a supervisor`() = runTest {
        val log = mutableListOf<String>()
        val handler = reporter(log)
        screenScope().onRoot(handler); advanceUntilIdle()
        assertEquals(listOf("report: boom"), log)
        screenScope().onChild(handler); advanceUntilIdle()
        assertEquals(1, log.size)
        assertEquals(listOf("boom"), crashes)
        screenScope().underSupervisor(handler); advanceUntilIdle()
        assertEquals(2, log.size)
    }

    // 2.2.7
    @Test fun `the upload survives the screen, and the caller sees errors`() = runTest {
        val reported = mutableListOf<Throwable>()
        val appScope = createAppScope(StandardTestDispatcher(testScheduler)) { reported += it }
        val uploaded = mutableListOf<String>()
        val screen = screenScope()
        screen.launch { DraftRepository(appScope) { delay(1_000); uploaded += it }.save("Hi") }
        delay(100)
        screen.cancel()
        advanceUntilIdle()
        assertEquals(listOf("Hi"), uploaded)
        assertFailsWith<IOException> { DraftRepository(appScope) { throw IOException("offline") }.save("Hi") }
        assertEquals(emptyList(), reported)
        appScope.launch { throw IOException("lost") }
        advanceUntilIdle()
        assertEquals(1, reported.size)
        appScope.cancel()
    }
}
