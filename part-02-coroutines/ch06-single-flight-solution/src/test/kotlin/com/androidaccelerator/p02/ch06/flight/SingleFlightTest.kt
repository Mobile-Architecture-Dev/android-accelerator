@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch06.flight

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SingleFlightTest {
    private val started = mutableListOf<String>()

    /** Like an application scope: a supervisor, on the test's virtual clock. */
    private fun TestScope.flight(load: suspend (String) -> String) = SingleFlight<String, String>(
        CoroutineScope(backgroundScope.coroutineContext + SupervisorJob(backgroundScope.coroutineContext[kotlinx.coroutines.Job])),
    ) { key -> started += key; delay(1_000); load(key) }

    @Test fun `1 - ten callers at the same time, one request`() = runTest {
        val flight = flight { "$it!" }
        assertEquals(List(10) { "mina!" }, List(10) { async { flight.get("mina") } }.awaitAll())
        assertEquals(listOf("mina"), started)
    }

    @Test fun `2 - different keys don't wait for each other`() = runTest {
        val flight = flight { it }
        listOf("a", "b", "c").map { async { flight.get(it) } }.awaitAll()
        assertEquals(1_000, currentTime)
    }

    @Test fun `3 - it isn't a cache, a later call loads again`() = runTest {
        val flight = flight { it }
        flight.get("a")
        flight.get("a")
        assertEquals(listOf("a", "a"), started)
    }

    @Test fun `4 - all callers get the error, and the next call tries again`() = runTest {
        var online = false
        val flight = flight { if (online) it else throw IOException("offline") }
        supervisorScope {
            val calls = List(3) { async { flight.get("a") } }
            calls.forEach { assertFailsWith<IOException> { it.await() } }
        }
        assertEquals(1, started.size)
        online = true
        assertEquals("a", flight.get("a"))
    }

    @Test fun `5 - if the first caller leaves, the others still get their result`() = runTest {
        val flight = flight { "$it!" }
        val first = launch { flight.get("a") }
        advanceTimeBy(200)
        val second = async { flight.get("a") }
        advanceTimeBy(200)
        first.cancel()
        assertEquals("a!", second.await())
        assertEquals(listOf("a"), started)
    }
}
