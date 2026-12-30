package com.androidaccelerator.p10.ch05.stubborn

import java.io.IOException
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class StubbornTest {
    private val asked = mutableListOf<Long>()
    private var open = 0
    private val script = ArrayDeque<suspend FlowCollector<Message>.() -> Unit>()
    private val line = Line { after ->
        flow { asked += after; open++; try { (script.removeFirstOrNull() ?: { awaitCancellation() })() } finally { open-- } }
    }
    private val events = mutableListOf<Event>()
    private val texts get() = events.filterIsInstance<Event.Received>().map { it.message.text }
    private fun m(n: Long) = Message(n, "m$n")
    /** nextLong(n) → n - 1: always the longest possible wait. */
    private val longest = object : Random() { override fun nextBits(bitCount: Int) = 0; override fun nextLong(until: Long) = until - 1 }
    private fun TestScope.start(visible: Flow<Boolean> = flowOf(true), random: Random = longest) =
        backgroundScope.launch { StubbornFeed(line, random).events(visible).collect { events += it } }.also { runCurrent() }

    @Test fun `1 messages arrive in order`() = runTest { script += { emit(m(1)); emit(m(2)); awaitCancellation() }; start(); assertEquals(listOf("m1", "m2"), texts) }

    @Test fun `2 after a break, it goes on where it stopped`() = runTest {
        script += { emit(m(1)); emit(m(2)); throw IOException("lift") }; script += { emit(m(3)); awaitCancellation() }
        start(); advanceTimeBy(1_001); assertEquals(listOf("m1", "m2", "m3"), texts); assertEquals(listOf(0L, 2L), asked)
    }

    @Test fun `3 a polite goodbye is a break, too`() = runTest { script += { emit(m(1)) }; start(); advanceTimeBy(1_001); assertEquals(listOf(0L, 1L), asked) }

    @Test fun `4 longer and longer, but never longer than a minute`() = runTest {
        repeat(9) { script += { throw IOException() } }; val times = mutableListOf<Long>(); start()
        repeat(300) { val before = asked.size; advanceTimeBy(1_000); runCurrent(); if (asked.size > before && times.size < 8) times += currentTime / 1000 }
        assertEquals(listOf(1L, 2, 4, 8, 16, 32, 60, 60), times.zip(listOf(0L) + times) { a, b -> a - b })
    }

    @Test fun `5 a message resets the patience`() = runTest {
        repeat(4) { script += { throw IOException() } }; script += { emit(m(1)); throw IOException() }
        start(); advanceTimeBy(15_001); assertEquals(Event.Waiting(1), events.last())
    }

    @Test fun `6 there's jitter`() = runTest {
        val spread = List(50) { seed -> val f = StubbornFeed({ flow { throw IOException() } }, Random(seed)); val t0 = currentTime
            var second = 0L; val job = launch { f.events(flowOf(true)).collect { if (it == Event.Waiting(2)) second = currentTime - t0 } }
            advanceTimeBy(1_002); runCurrent(); job.cancel(); second }
        assertTrue(spread.toSet().size > 25, "$spread")
    }

    @Test fun `7 doubles are swallowed`() = runTest { script += { emit(m(1)); emit(m(1)); emit(m(2)); awaitCancellation() }; start(); assertEquals(listOf("m1", "m2"), texts) }

    @Test fun `8 a gap is noticed, and filled`() = runTest {
        script += { emit(m(1)); emit(m(4)); awaitCancellation() }; script += { emit(m(2)); emit(m(3)); emit(m(4)); awaitCancellation() }
        start(); advanceTimeBy(1_001); assertEquals(listOf("m1", "m2", "m3", "m4"), texts); assertEquals(listOf(0L, 1L), asked)
    }

    @Test fun `9 nobody's looking, no socket`() = runTest {
        val visible = MutableStateFlow(true); script += { emit(m(1)); awaitCancellation() }; start(visible); assertEquals(1, open)
        visible.value = false; runCurrent(); assertEquals(0, open); advanceTimeBy(600_000); assertEquals(1, asked.size)
        visible.value = true; runCurrent(); assertEquals(listOf(0L, 1L), asked)
    }

    @Test fun `10 a real bug isn't hidden`() = runTest {
        assertFailsWith<IllegalStateException> { StubbornFeed({ flow { error("a bug") } }).events(flowOf(true)).toList() }
    }
}
