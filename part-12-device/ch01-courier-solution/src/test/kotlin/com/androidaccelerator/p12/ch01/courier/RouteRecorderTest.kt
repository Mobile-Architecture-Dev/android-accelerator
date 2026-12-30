package com.androidaccelerator.p12.ch01.courier

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RouteRecorderTest {
    private val recorder = RouteRecorder()

    /** The courier rides 10 meters per second, straight ahead. */
    private fun at(second: Int, x: Double = second * 10.0, accuracy: Double = 8.0) =
        Fix(x, 0.0, accuracy, second * 1000L)

    private fun ride(seconds: IntRange) = seconds.forEach { recorder.offer(at(it)) }

    @Test fun `1 - five good positions make one batch`() {
        ride(1..4)
        assertNull(recorder.nextBatch(4_000))
        recorder.offer(at(5))
        assertEquals((1..5).map { at(it) }, recorder.nextBatch(5_000)?.fixes)
    }

    @Test fun `2 - a position that could be anywhere is no position`() {
        assertFalse(recorder.offer(at(1, accuracy = 400.0)))
        assertTrue(recorder.offer(at(2)))
    }

    @Test fun `3 - nobody jumps across town and back`() {
        assertTrue(recorder.offer(at(1)))
        assertFalse(recorder.offer(at(2, x = 900.0)))
        assertTrue(recorder.offer(at(3)))
    }

    @Test fun `4 - but maybe the first position was the wrong one`() {
        assertTrue(recorder.offer(at(1, x = 9_000.0)))
        assertFalse(recorder.offer(at(2)))
        assertFalse(recorder.offer(at(3)))
        assertTrue(recorder.offer(at(4)))
        assertTrue(recorder.offer(at(5)))
    }

    @Test fun `5 - waiting at a red light is one position a minute`() {
        assertTrue(recorder.offer(at(1, x = 0.0)))
        val kept = (2..121).count { recorder.offer(at(it, x = (it % 3).toDouble())) }
        assertEquals(2, kept)
    }

    @Test fun `6 - a small batch leaves after half a minute`() {
        ride(1..2)
        assertNull(recorder.nextBatch(30_999))
        assertEquals(2, recorder.nextBatch(31_000)?.fixes?.size)
    }

    @Test fun `7 - no answer means the same batch again`() {
        ride(1..10)
        val first = assertNotNull(recorder.nextBatch(10_000))
        assertEquals(first, recorder.nextBatch(12_000))
        recorder.confirm(first.id)
        val second = assertNotNull(recorder.nextBatch(12_000))
        assertTrue(second.id != first.id)
        assertEquals((6..10).map { at(it) }, second.fixes)
    }

    @Test fun `8 - a long tunnel makes the route coarser, not shorter`() {
        ride(1..500)
        val all = generateSequence { recorder.nextBatch(999_000)?.also { recorder.confirm(it.id) } }
            .flatMap { it.fixes }.toList()
        assertTrue(all.size in 50..100, "kept ${all.size}")
        assertEquals(at(1), all.first())
        assertEquals(at(500), all.last())
        assertEquals(all.sortedBy { it.atMs }, all)
    }
}
