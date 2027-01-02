package com.androidaccelerator.p22.ch01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class FlavoredTest {
    @Test fun `top tracks, ties by name`() {
        val plays = listOf("rain", "sun", "rain", "wind", "sun", "rain", "fog")
        assertEquals(listOf("rain", "sun"), topTracks(plays, 2))
        assertEquals(listOf("rain", "sun", "fog"), topTracks(plays, 3))
    }

    @Test fun `both lru caches forget the same one`() {
        val byHand = Lru<String, Int>(2)
        val short = ShortLru<String, Int>(2)
        for (put in listOf<(String, Int) -> Unit>(byHand::put, { k, v -> short[k] = v })) { put("a", 1); put("b", 2) }
        byHand.get("a"); short["a"]
        byHand.put("c", 3); short["c"] = 3
        assertNull(byHand.get("b")); assertNull(short["b"])
        assertEquals(1, byHand.get("a")); assertEquals(1, short["a"])
    }

    private val thread = listOf(Comment(1, "Hi", listOf(Comment(2, "Hey", listOf(Comment(3, "Ho"))), Comment(4, "Yo"))), Comment(5, "Bye"))

    @Test fun `comments become rows`() {
        assertEquals(listOf(Row(1, 0), Row(2, 1), Row(3, 2), Row(4, 1), Row(5, 0)), rows(thread))
        assertEquals(listOf(1, 2, 4, 5), rows(thread, collapsed = setOf(2)).map { it.id })
    }

    @Test fun `a comment 100,000 levels deep is no problem for the stack version`() {
        var deep = Comment(0, "")
        repeat(100_000) { deep = Comment(it + 1, "", listOf(deep)) }
        assertEquals(100_001, rows(listOf(deep)).size)
    }

    @Test fun `at most two calls in any second`() {
        val limiter = WindowLimiter(2, 1000)
        assertEquals(listOf(true, true, false, true), listOf(0L, 900L, 999L, 1000L).map(limiter::tryCall))
    }

    @Test fun `the same taps, twice`() {
        val taps = listOf(0L, 100L, 200L, 900L)
        assertEquals(listOf(200L, 900L), debounced(taps, 300))
        assertEquals(listOf(0L, 900L), throttled(taps, 300))
    }

    @Test fun `subtracting isn't comparing`() {
        assertEquals(listOf(-10, Int.MAX_VALUE), listOf(Int.MAX_VALUE, -10).sortedWith(order))
        assertEquals(listOf(Int.MAX_VALUE, -10), listOf(Int.MAX_VALUE, -10).sortedWith(brokenOrder))
    }

    @Test fun `a heap isn't a sorted list`() {
        val values = listOf(5, 1, 4, 2, 3)
        assertNotEquals(listOf(1, 2, 3, 4, 5), heapAsList(values))
        assertEquals(listOf(1, 2, 3, 4, 5), heapInOrder(values))
    }

    @Test fun `an array as a key is never found again`() {
        assertEquals(null, hashMapOf(intArrayOf(1, 2) to "x")[intArrayOf(1, 2)])
        assertEquals("x", hashMapOf(listOf(1, 2) to "x")[listOf(1, 2)])
    }
}
