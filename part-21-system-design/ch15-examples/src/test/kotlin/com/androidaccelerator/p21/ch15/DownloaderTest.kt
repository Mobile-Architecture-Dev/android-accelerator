package com.androidaccelerator.p21.ch15

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest

class DownloaderTest {
    private val started = mutableListOf<String>()
    private fun TestScope.downloader(max: Int = 3, perHost: Int = 3) = Downloader(backgroundScope, max, perHost) { url ->
        started += url
        delay(1_000)
        if ("broken" in url) error("404")
    }

    @Test fun `who's important goes next, and nobody is interrupted`() = runTest {
        val loads = downloader(max = 1)
        loads.enqueue("https://a/1")
        loads.enqueue("https://a/2")
        loads.enqueue("https://a/3", Priority.HIGH)
        advanceTimeBy(5_000)
        assertEquals(listOf("https://a/1", "https://a/3", "https://a/2"), started)
    }

    @Test fun `a slow server doesn't get all the places`() = runTest {
        val loads = downloader(max = 3, perHost = 2)
        listOf("https://slow/1", "https://slow/2", "https://slow/3", "https://fast/1").forEach { loads.enqueue(it) }
        advanceTimeBy(10)
        assertEquals(listOf("https://slow/1", "https://slow/2", "https://fast/1"), started)
        assertEquals(State.WAITING, loads.state("https://slow/3"))
    }

    @Test fun `pause makes room, and resume gets in line again`() = runTest {
        val loads = downloader(max = 1)
        loads.enqueue("https://a/1")
        loads.enqueue("https://a/2")
        advanceTimeBy(500)
        loads.pause("https://a/1")
        loads.resume("https://a/1")
        advanceTimeBy(100)
        assertEquals(State.RUNNING, loads.state("https://a/2"))
        assertEquals(State.WAITING, loads.state("https://a/1"))
        advanceTimeBy(5_000)
        assertEquals(State.DONE, loads.state("https://a/1"))
    }

    @Test fun `twice the same is once, and an error blocks nobody`() = runTest {
        val loads = downloader(max = 1)
        loads.enqueue("https://a/broken")
        loads.enqueue("https://a/broken")
        loads.enqueue("https://a/2")
        advanceTimeBy(5_000)
        assertEquals(listOf("https://a/broken", "https://a/2"), started)
        assertEquals(State.FAILED, loads.state("https://a/broken"))
        assertEquals(State.DONE, loads.state("https://a/2"))
    }

    @Test fun `half a file is only continued if it's still the same`() {
        val part = Part(500, "\"v1\"")
        assertEquals(mapOf("Range" to "bytes=500-", "If-Range" to "\"v1\""), headersFor(part))
        assertEquals(emptyMap(), headersFor(Part(500, null)))
        assertEquals(Write.APPEND, whatToDo(206, part, rangeStart = 500, totalBytes = 900))
        assertEquals(Write.ERROR, whatToDo(206, part, rangeStart = 0, totalBytes = 900))
        assertEquals(Write.START_OVER, whatToDo(200, part, null, 900))
        assertEquals(Write.ALREADY_COMPLETE, whatToDo(416, part, null, 500))
    }
}
