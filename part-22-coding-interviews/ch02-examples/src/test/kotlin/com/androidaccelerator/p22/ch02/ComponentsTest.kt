package com.androidaccelerator.p22.ch02

import java.util.concurrent.CountDownLatch
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class ComponentsTest {
    private fun together(threads: Int, work: (Int) -> Unit) {
        val start = CountDownLatch(1)
        val all = List(threads) { thread { start.await(); work(it) } }
        start.countDown()
        all.forEach { it.join(10_000) }
    }

    @Test fun `the cache forgets the one that wasn't used, and whatever is too old`() {
        var now = 0L
        val cache = TtlCache<String, Int>(2, 100) { now }
        cache.put("a", 1); cache.put("b", 2); cache.get("a"); cache.put("c", 3)
        assertNull(cache.get("b")); assertEquals(1, cache.get("a"))
        now = 99; assertEquals(1, cache.get("a"))
        now = 100; assertNull(cache.get("a"))
    }

    @Test fun `in an access-ordered map, reading is writing`() {
        val map = LinkedHashMap<String, Int>(16, 0.75f, true).apply { put("a", 1); put("b", 2) }
        map["a"]
        assertEquals(listOf("b", "a"), map.keys.toList())
        assertFailsWith<ConcurrentModificationException> { for (key in map.keys) map["b"] }
    }

    @Test fun `settings are created once`() {
        val created = AtomicInteger()
        val settings = Settings()
        together(8) { settings.getOrPut("theme") { created.incrementAndGet().toString() } }
        assertEquals(1, created.get())
    }

    @Test fun `eight threads never get more than the bucket holds`() {
        val bucket = TokenBucket(100, 10.0) { 0 }
        val got = AtomicInteger()
        together(8) { repeat(1000) { if (bucket.tryTake()) got.incrementAndGet() } }
        assertEquals(100, got.get())
    }

    @Test fun `the bucket fills up again, but never over the edge`() {
        var now = 0L
        val bucket = TokenBucket(2, 1.0) { now }
        assertEquals(listOf(true, true, false), List(3) { bucket.tryTake() })
        now = 1_000_000_000; assertEquals(listOf(true, false), List(2) { bucket.tryTake() })
        now = 60_000_000_000; assertEquals(listOf(true, true, false), List(3) { bucket.tryTake() })
    }

    @Test fun `debounce and throttle`() = runTest {
        val log = mutableListOf<String>()
        val debouncer = Debouncer(backgroundScope, 300)
        for (text in listOf("t", "te", "tea")) { debouncer.submit { log += text }; delay(100) }
        delay(300)
        assertEquals(listOf("tea"), log)
        val throttle = Throttle(500) { currentTime }
        assertEquals(listOf(true, false, true), List(3) { throttle.tryRun { }.also { delay(250) } })
    }

    @Test fun `retry doubles the limit, and gives up at the end`() = runTest {
        var tries = 0
        val error = assertFailsWith<IllegalStateException> {
            retry<Unit>(4, firstDelay = 100, random = Max, isWorthIt = { true }) { tries++; error("no") }
        }
        assertEquals("no", error.message); assertEquals(4, tries); assertEquals(100L + 200 + 400, currentTime)
    }

    private object Max : Random() {
        override fun nextBits(bitCount: Int) = error("unused")
        override fun nextLong(until: Long) = until - 1
    }

    @Test fun `retry doesn't repeat a cancellation or a hopeless case`() = runTest {
        var tries = 0
        assertFailsWith<CancellationException> { retry<Unit>(4, isWorthIt = { true }) { tries++; throw CancellationException() } }
        assertFailsWith<IllegalStateException> { retry<Unit>(4, isWorthIt = { false }) { tries++; error("401") } }
        assertEquals(2, tries)
    }

    @Test fun `nothing is lost in the buffer, and nothing comes twice`() {
        val buffer = BoundedBuffer<Int>(3)
        val taken = ConcurrentLinkedQueue<Int>()
        together(8) { i -> repeat(500) { n -> if (i < 4) buffer.put(i * 500 + n) else taken += buffer.take() } }
        assertEquals((0 until 2000).toList(), taken.sorted())
    }

    @Test fun `the conveyor keeps the order, and sorts by time`() {
        val log = ConcurrentLinkedQueue<String>()
        val conveyor = Conveyor("belt")
        val done = CountDownLatch(1)
        conveyor.post(60) { log += "late"; done.countDown() }
        conveyor.post { log += "1 on ${Thread.currentThread().name}" }
        conveyor.post { log += "2" }
        assertTrue(done.await(5, TimeUnit.SECONDS))
        assertEquals(listOf("1 on belt", "2", "late"), log.toList())
        conveyor.post(60_000) { log += "never" }
        conveyor.post { log += "last" }
        conveyor.quit(); conveyor.join()
        assertEquals("last", log.last())
        assertEquals(false, conveyor.post { })
    }

    @Test fun `the bus delivers by type, until somebody cancels`() {
        val log = mutableListOf<Any>()
        val bus = EventBus()
        val subscription = bus.on(String::class.java) { log += it }
        bus.publish("a"); bus.publish(1); subscription.cancel(); bus.publish("b")
        assertEquals(listOf<Any>("a"), log)
    }

    @Test fun `observers never see the past after the future`() {
        repeat(50) {
            val observable = Observable(0)
            val numbers = AtomicInteger()
            val seen = List(4) { mutableListOf<Int>() }
            seen.forEach { list -> observable.observe { list += it } }
            val lock = Any()
            together(4) { repeat(100) { synchronized(lock) { numbers.incrementAndGet() }.let { observable.value = it } } }
            // The last value set is the last value seen by everybody.
            seen.forEach { assertEquals(observable.value, it.last()) }
        }
    }

    @Test fun `a new observer gets the current value first`() {
        val observable = Observable("old")
        val log = mutableListOf<String>()
        val subscription = observable.observe { log += it }
        observable.value = "new"; subscription.cancel(); observable.value = "newer"
        assertEquals(listOf("old", "new"), log)
    }

    //        0
    //      1   2
    //     3 4 5 6
    private val parent = intArrayOf(-1, 0, 0, 1, 1, 2, 2)

    @Test fun `lock tree without one big lock`() {
        val tree = AtomicLockTree(parent)
        assertTrue(tree.lock(3, 7))
        assertEquals(listOf(false, false, false, true), listOf(tree.lock(1, 8), tree.lock(0, 8), tree.lock(3, 8), tree.lock(4, 8)))
        assertEquals(listOf(false, true, false), listOf(tree.unlock(3, 8), tree.unlock(3, 7), tree.unlock(3, 7)))
        assertEquals(listOf(true, true), listOf(tree.unlock(4, 8), tree.lock(1, 8)))
    }

    @Test fun `never two on the same path at the same time`() {
        val tree = AtomicLockTree(parent)
        val inside = Array(7) { AtomicInteger() }
        val problems = AtomicInteger()
        val successes = AtomicInteger()
        fun path(node: Int) = generateSequence(parent[node]) { parent[it] }.takeWhile { it >= 0 }
        together(8) { user ->
            val random = Random(user)
            repeat(20_000) {
                val node = random.nextInt(7)
                if (!tree.lock(node, user + 1)) return@repeat
                successes.incrementAndGet()
                if (inside[node].incrementAndGet() != 1) problems.incrementAndGet()
                if (path(node).any { inside[it].get() != 0 }) problems.incrementAndGet()
                inside[node].decrementAndGet()
                tree.unlock(node, user + 1)
            }
        }
        assertEquals(0, problems.get())
        assertTrue(successes.get() > 0)
        assertTrue(tree.lock(0, 1), "nothing is left over")
    }

    @Test fun `channel, bus, and lane`() = runTest {
        val channel = buffer<Int>(3)
        launch { repeat(10) { channel.send(it) }; channel.close() }
        assertEquals((0..9).toList(), buildList { for (i in channel) add(i) })

        val bus = FlowBus()
        val heard = mutableListOf<String>()
        backgroundScope.launch { bus.on<String>().collect { heard += it } }
        runCurrent()
        bus.events.emit(1); bus.events.emit("hi"); runCurrent()
        assertEquals(listOf("hi"), heard)
    }

    @Test fun `one lane needs no lock`() = runTest {
        var counter = 0
        val lane = Lane(this, Dispatchers.Default)
        List(1000) { lane.post { counter++ } }.joinAll()
        assertEquals(1000, counter)
    }

    @Test fun `only the last search counts`() = runTest {
        val typed = flow { emit("t"); delay(100); emit("te"); delay(400); emit("tea"); delay(1000) }
        // "te" starts to load after 300 ms of quiet, but "tea" comes before it has finished.
        assertEquals(listOf("TEA"), typed.search(300.milliseconds) { delay(500); it.uppercase() }.toList())
    }

    @Test fun `the loading cache loads once per key, and keys don't wait for each other`() = runTest {
        var loads = 0
        val cache = LoadingCache<String, String> { loads++; delay(1000); it.uppercase() }
        assertEquals(listOf("A", "A", "B"), listOf("a", "a", "b").map { async { cache.get(it) } }.awaitAll())
        assertEquals(2, loads); assertEquals(1000, currentTime)
    }
}
