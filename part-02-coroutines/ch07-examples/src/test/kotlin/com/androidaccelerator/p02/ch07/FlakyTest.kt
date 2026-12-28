@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.*

/** Tests that lie, and tests that sometimes lie. */
class FlakyTest {
    private fun brokenLogin() = MutableStateFlow("Error")      // should be "Welcome"

    @Test fun `green, although the login is broken`() = runTest {
        val state = brokenLogin()
        backgroundScope.launch {
            state.collect { assertEquals("Welcome", it) }
        }
    }

    @Test fun `the same check, done right`() {
        assertFails {
            runTest { assertEquals("Welcome", brokenLogin().first()) }
        }
    }

    @Test fun `an event that comes before the collector is lost`() = runTest {
        val events = MutableSharedFlow<String>(); val seen = mutableListOf<String>()
        backgroundScope.launch { events.collect { seen += it } }
        events.emit("too early"); runCurrent(); events.emit("in time"); runCurrent()
        assertEquals(listOf("in time"), seen)
    }

    @Test fun `sleeping is a lottery`() {
        fun failures(work: Long, sleep: Long) = runBlocking(Dispatchers.Default) {
            val failed = CopyOnWriteArrayList<Int>(); val scope = CoroutineScope(Dispatchers.Default)
            repeat(100) { n -> var done = false; scope.launch { delay(work); done = true }; Thread.sleep(sleep); if (!done) failed += n }
            scope.cancel(); failed.size
        }
        println("work 10 ms, sleep 11/12/15 ms: ${listOf(11L, 12L, 15L).map { failures(10, it) }} of 100 failed")
    }

    @Test fun `an exception in a scope of its own does not fail the test`() = runTest {
        val scope = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler) + CoroutineExceptionHandler { _, _ -> })
        scope.launch { error("nobody hears me") }; advanceUntilIdle()
    }
}
