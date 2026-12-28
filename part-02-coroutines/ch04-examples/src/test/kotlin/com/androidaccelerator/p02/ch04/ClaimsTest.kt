@file:OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)

package com.androidaccelerator.p02.ch04

import com.androidaccelerator.p02.ch04.s1_cold.prices
import com.androidaccelerator.p02.ch04.s2_operators.Weather
import com.androidaccelerator.p02.ch04.s2_operators.retryWithBackoff
import com.androidaccelerator.p02.ch04.s2_operators.weather
import com.androidaccelerator.p02.ch04.s4_combining.answers
import com.androidaccelerator.p02.ch04.s4_combining.combined
import com.androidaccelerator.p02.ch04.s4_combining.merged
import com.androidaccelerator.p02.ch04.s4_combining.zipped
import com.androidaccelerator.p02.ch04.s5_typeahead.results
import com.androidaccelerator.p02.ch04.s6_backpressure.draw
import com.androidaccelerator.p02.ch04.s6_backpressure.ticks
import com.androidaccelerator.p02.ch04.s7_callback.PriceListener
import com.androidaccelerator.p02.ch04.s7_callback.PriceSdk
import com.androidaccelerator.p02.ch04.s8_inside.myDebounce
import com.androidaccelerator.p02.ch04.s8_inside.myFilter
import com.androidaccelerator.p02.ch04.s8_inside.myMap
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.*
import com.androidaccelerator.p02.ch04.s3_context.buggy.lines as buggyLines
import com.androidaccelerator.p02.ch04.s3_context.fixed.lines as fixedLines
import com.androidaccelerator.p02.ch04.s7_callback.buggy.prices as buggyPrices
import com.androidaccelerator.p02.ch04.s7_callback.fixed.prices as fixedPrices

private class FakeSdk : PriceSdk {
    val listeners = mutableListOf<PriceListener>()
    override fun register(listener: PriceListener) { listeners += listener }
    override fun unregister(listener: PriceListener) { listeners -= listener }
}

class ClaimsTest {
    // 2.4.1
    @Test fun `a cold flow runs once for each collector`() = runTest {
        val log = mutableListOf<String>()
        val flow = prices(log)
        assertEquals(emptyList(), log)
        assertEquals(listOf(100, 105), flow.toList())
        assertEquals(1_000, currentTime)
        flow.toList()
        assertEquals(listOf("connect", "done", "connect", "done"), log)
        log.clear()
        assertEquals(100, flow.first())
        assertEquals(listOf("connect"), log)          // first() cancels the rest
    }

    @Test fun `collect suspends until the flow has ended`() = runTest {
        val log = mutableListOf<String>()
        launch {
            prices(mutableListOf()).collect { log += "$it" }
            log += "after collect"
        }
        advanceTimeBy(500); assertEquals(listOf("100"), log)
        advanceUntilIdle(); assertEquals(listOf("100", "105", "after collect"), log)
    }

    // 2.4.2
    @Test fun `loading, ready, offline`() = runTest {
        val source = flow { emit(21); throw IOException("no network") }
        assertEquals(listOf(Weather.Loading, Weather.Ready("21 °C"), Weather.Offline), weather(source).toList())
        assertFailsWith<IllegalStateException> { weather(flow { error("bug") }).toList() }
    }

    @Test fun `catch does not see what fails below it`() = runTest {
        var caught = false
        assertFailsWith<IOException> {
            flowOf(1).catch { caught = true }.collect { throw IOException("in the collector") }
        }
        assertFalse(caught)
        flowOf(1).onEach { throw IOException() }.catch { caught = true }.collect()
        assertTrue(caught)
    }

    @Test fun `after catch, the flow is over`() = runTest {
        val seen = flow { emit(1); throw IOException(); }.catch { emit(-1) }.onCompletion { emit(99) }.toList()
        assertEquals(listOf(1, -1, 99), seen)
    }

    @Test fun `retry waits 1, 2 and 4 seconds, then gives up`() = runTest {
        var attempts = 0
        val source = flow<Int> { attempts++; throw IOException() }
        assertFailsWith<IOException> { source.retryWithBackoff().collect() }
        assertEquals(4, attempts); assertEquals(7_000, currentTime)
    }

    // 2.4.3
    @Test fun `emit from another context fails, flowOn works`(): Unit = runBlocking {
        val file = File.createTempFile("report", ".txt").apply { writeText("a\nb"); deleteOnExit() }
        val e = assertFailsWith<IllegalStateException> { buggyLines(file, Dispatchers.IO).collect() }
        assertTrue("Flow invariant is violated" in e.message!!, e.message)
        assertEquals(listOf("a", "b"), fixedLines(file, Dispatchers.IO).toList())
        val main = Thread.currentThread()
        var above: Thread? = null; var below: Thread? = null
        flowOf(1).onEach { above = Thread.currentThread() }.flowOn(Dispatchers.IO).onEach { below = Thread.currentThread() }.collect()
        assertNotSame(main, above); assertSame(main, below)
    }

    // 2.4.4
    @Test fun `zip, combine, merge`() = runTest {
        assertEquals(listOf("1A", "2B"), zipped.toList())
        assertEquals(listOf("2A", "3A", "3B"), combined.toList())
        assertEquals(listOf("1", "2", "A", "3", "B"), merged.toList())
    }

    @Test fun `the three flatMaps`() = runTest {
        val queries = flow { emit("a"); delay(100); emit("b") }
        suspend fun run(f: Flow<String>): Pair<List<String>, Long> { val t = currentTime; return f.toList() to currentTime - t }
        assertEquals(listOf("a: cache", "a: network", "b: cache", "b: network") to 900L, run(queries.flatMapConcat { answers(it) }))
        assertEquals(listOf("a: cache", "b: cache", "a: network", "b: network") to 500L, run(queries.flatMapMerge { answers(it) }))
        assertEquals(listOf("b: cache", "b: network") to 500L, run(queries.flatMapLatest { answers(it) }))
    }

    // 2.4.5
    @Test fun `typeahead - one search per pause, stale ones are cancelled`() = runTest {
        val started = mutableListOf<String>(); val finished = mutableListOf<String>()
        val typed = flow {
            for (t in listOf("k", "ko", "kot")) { emit(t); delay(100) }
            delay(400)            // pause: "kot" is searched
            emit("kotl"); delay(100); emit("kot"); delay(400)   // back to the same text
            emit("kotlin"); delay(2_000)
        }
        val out = results(typed) { q -> started += q; delay(if (q == "kot") 1_500 else 200); finished += q; listOf(q) }.toList()
        assertEquals(listOf("kot", "kotlin"), started)
        assertEquals(listOf("kotlin"), finished)
        assertEquals(listOf(listOf("kotlin")), out)
    }

    @Test fun `a blocking search is not cancelled, but its result is not shown`(): Unit = runBlocking {
        val finished = AtomicInteger()
        val seen = flow { emit("a"); delay(50); emit("b") }
            .flatMapLatest { q -> flow { emit(withContext(Dispatchers.IO) { Thread.sleep(150); finished.incrementAndGet(); q }) } }.toList()
        assertEquals(listOf("b"), seen); assertEquals(2, finished.get())
    }

    // 2.4.6
    private suspend fun TestScope.timed(block: suspend (MutableList<Int>) -> Unit): Pair<List<Int>, Long> {
        val t = currentTime; val l = mutableListOf<Int>(); block(l); return l.toList() to currentTime - t
    }

    @Test fun `backpressure in four versions`() = runTest {
        assertEquals(listOf(1, 2, 3, 4, 5) to 2_000L, timed { d -> ticks.collect { draw(it, d) } })
        assertEquals(listOf(1, 2, 3, 4, 5) to 1_600L, timed { d -> ticks.buffer().collect { draw(it, d) } })
        val conflated = timed { d -> ticks.conflate().collect { draw(it, d) } }
        println("conflate: $conflated")
        assertEquals(5, conflated.first.last()); assertTrue(conflated.first.size < 5)
        assertEquals(listOf(5) to 800L, timed { d -> ticks.collectLatest { draw(it, d) } })
    }

    // 2.4.7
    @Test fun `the fixed wrapper unregisters`() = runTest {
        val buggy = FakeSdk(); val fixed = FakeSdk()
        val a = launch { buggy.buggyPrices().collect() }; val b = launch { fixed.fixedPrices().collect() }
        runCurrent(); assertEquals(1, buggy.listeners.size); assertEquals(1, fixed.listeners.size)
        a.cancelAndJoin(); b.cancelAndJoin()
        assertEquals(1, buggy.listeners.size); assertEquals(0, fixed.listeners.size)
    }

    @Test fun `the buggy wrapper blocks the SDK's thread when the buffer is full`(): Unit = runBlocking {
        val sdk = FakeSdk(); val sent = AtomicInteger()
        val job = launch(Dispatchers.Default) { sdk.buggyPrices().collect { delay(10_000) } }
        while (sdk.listeners.isEmpty()) delay(5)
        val t = thread(isDaemon = true) { repeat(1_000) { sdk.listeners[0].onPrice(it); sent.incrementAndGet() } }
        delay(400)
        println("SDK thread stuck after ${sent.get()} prices, alive=${t.isAlive}")
        assertTrue(t.isAlive && sent.get() in 64..70)
        job.cancel()
    }

    @Test fun `trySend drops when full, conflate keeps the newest`() = runTest {
        val sdk = FakeSdk(); val seen = mutableListOf<Int>()
        val job = launch { sdk.fixedPrices().collect { seen += it; delay(1_000) } }
        runCurrent()
        repeat(500) { sdk.listeners[0].onPrice(it) }
        advanceTimeBy(3_000)
        assertEquals(499, seen.last()); assertTrue(seen.size <= 2, "$seen")
        job.cancel()
        // without conflate: the newest ones are lost
        val plain = callbackFlow { repeat(500) { trySend(it) }; close() }.toList()
        assertEquals(65, plain.size); assertEquals(64, plain.last())    // 1 handed over directly + 64 in the buffer
    }

    @Test fun `callbackFlow without awaitClose fails`() = runTest {
        val e = assertFailsWith<IllegalStateException> { callbackFlow<Int> { trySend(1) }.collect() }
        assertTrue("awaitClose" in e.message!!, e.message)
    }

    // 2.4.8
    @Test fun `my operators behave like the real ones`() = runTest {
        val source = flowOf(1, 2, 3, 4)
        assertEquals(source.map { it * 2 }.filter { it > 2 }.toList(), source.myMap { it * 2 }.myFilter { it > 2 }.toList())
        fun typed() = flow { emit(1); delay(90); emit(2); delay(90); emit(3); delay(1_010); emit(4); delay(1_010); emit(5) }
        assertEquals(typed().debounce(1_000).toList(), typed().myDebounce(1_000).toList())
        assertEquals(listOf(3, 4, 5), typed().myDebounce(1_000).toList())
        // the order of the operators, element by element
        val log = mutableListOf<String>()
        flowOf(1, 2).onEach { log += "a$it" }.map { log += "b$it"; it }.collect { log += "c$it" }
        assertEquals(listOf("a1", "b1", "c1", "a2", "b2", "c2"), log)
    }

    @Test fun `at the end, the library is faster`() = runTest {
        flowOf(1).debounce(1_000).toList(); assertEquals(0, currentTime)
        flowOf(1).myDebounce(1_000).toList(); assertEquals(1_000, currentTime)
    }
}
