package com.androidaccelerator.p21.ch12.sharing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

class SharedLoadsTest {
    private val started = mutableListOf<String>()
    private val canceled = mutableListOf<String>()

    private fun TestScope.sharing(): Sharing<String, String> = SharedLoads(backgroundScope) { key ->
        started += key
        try {
            delay(1_000)
        } catch (e: CancellationException) {
            canceled += key
            throw e
        }
        if (key == "broken") error("404")
        "picture of $key"
    }

    @Test fun `one caller gets the picture`() = runTest {
        assertEquals("picture of ana", sharing().get("ana"))
    }

    @Test fun `ten avatars, one download`() = runTest {
        val sharing = sharing()
        val pictures = List(10) { async { sharing.get("ana") } }.awaitAll()
        assertEquals(setOf("picture of ana"), pictures.toSet())
        assertEquals(listOf("ana"), started)
    }

    @Test fun `different people are loaded at the same time`() = runTest {
        val sharing = sharing()
        listOf("ana", "bo").map { async { sharing.get(it) } }.awaitAll()
        assertEquals(1_000, testScheduler.currentTime)
        assertEquals(2, started.size)
    }

    @Test fun `one scrolls away, and the others still get it`() = runTest {
        val sharing = sharing()
        val first = launch { sharing.get("ana") }
        val second = async { sharing.get("ana") }
        advanceTimeBy(500)
        first.cancel()
        assertEquals("picture of ana", second.await())
        assertEquals(1, started.size)
    }

    @Test fun `all scroll away, and the download stops`() = runTest {
        val sharing = sharing()
        val jobs = List(3) { launch { sharing.get("ana") } }
        advanceTimeBy(500)
        jobs.forEach { it.cancel() }
        runCurrent()
        assertEquals(listOf("ana"), canceled)
        assertEquals(0, sharing.running)
    }

    @Test fun `who comes back later gets a new download`() = runTest {
        val sharing = sharing()
        val job = launch { sharing.get("ana") }
        advanceTimeBy(500)
        job.cancel()
        runCurrent()
        assertEquals("picture of ana", sharing.get("ana"))
        assertEquals(2, started.size)
    }

    @Test fun `an error reaches everybody who waited`() = runTest {
        val sharing = sharing()
        val results = List(3) { async { runCatching { sharing.get("broken") }.isFailure } }.awaitAll()
        assertTrue(results.all { it })
        assertEquals(1, started.size)
    }

    @Test fun `an error isn't kept`() = runTest {
        val sharing = sharing()
        repeat(2) { assertFailsWith<IllegalStateException> { sharing.get("broken") } }
        assertEquals(2, started.size)
        assertEquals(0, sharing.running)
    }

    @Test fun `nothing is left behind`() = runTest {
        val sharing = sharing()
        List(5) { async { sharing.get("ana") } }.awaitAll()
        advanceUntilIdle()
        assertEquals(0, sharing.running)
    }
}
