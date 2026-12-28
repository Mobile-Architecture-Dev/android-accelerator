package com.androidaccelerator.p01.ch05.counter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CounterTest {
    private fun assertNeverLosesAnOrder(new: () -> OrderCounter) = repeat(10) {
        assertEquals(400_000, hammer(new()))
    }

    @Test
    fun `the broken counter loses orders`() {
        val results = List(20) { hammer(BrokenCounter()) }
        assertTrue(results.any { it < 400_000 }, "all runs were correct by luck: $results")
        assertTrue(results.all { it <= 400_000 })
    }

    @Test
    fun `1 synchronized`() = assertNeverLosesAnOrder { SynchronizedCounter() }

    @Test
    fun `2 ReentrantLock`() = assertNeverLosesAnOrder { LockCounter() }

    @Test
    fun `3 AtomicInteger`() = assertNeverLosesAnOrder { AtomicCounter() }

    @Test
    fun `4 one thread owns the number`() = repeat(3) {
        ConfinedCounter().use { counter -> assertEquals(400_000, hammer(counter)) }
    }
}
