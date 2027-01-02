package com.androidaccelerator.p22.ch01

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PatternsTest {
    @Test fun hashing() {
        assertEquals(1 to 2, pairFor(intArrayOf(9, 3, 5, 7), 8))
        assertEquals(0 to 1, pairFor(intArrayOf(4, 4), 8))
        assertNull(pairFor(intArrayOf(4), 8)) // not twice the same one
    }

    @Test fun `two pointers`() {
        assertEquals(1 to 3, sortedPairFor(intArrayOf(1, 3, 5, 7), 10))
        assertNull(sortedPairFor(intArrayOf(), 10))
    }

    @Test fun `sliding window`() {
        assertEquals(3, longestWithoutRepeat("abcabcbb"))
        assertEquals(2, longestWithoutRepeat("abba")) // needs the maxOf
        assertEquals(0, longestWithoutRepeat(""))
    }

    @Test fun `prefix sums`() {
        assertEquals(2, piecesWithSum(intArrayOf(1, 1, 1), 2))
        assertEquals(3, piecesWithSum(intArrayOf(1, -1, 0), 0))
    }

    @Test fun `monotonic stack`() =
        assertContentEquals(intArrayOf(1, 1, 4, 2, 1, 1, 0, 0), daysUntilWarmer(intArrayOf(73, 74, 75, 71, 69, 72, 76, 73)))

    @Test fun `binary search finds the border with few questions`() {
        var asked = 0
        assertEquals(637, firstBroken(1000) { asked++; it >= 637 })
        assertEquals(true, asked <= 10)
        assertEquals(1, firstBroken(1) { true })
    }

    private val app = mapOf("home" to listOf("list", "profile"), "list" to listOf("detail", "home"), "profile" to listOf("settings"), "detail" to listOf("pay"))

    @Test fun bfs() {
        assertEquals(3, fewestTaps(app, "home", "pay"))
        assertEquals(0, fewestTaps(app, "home", "home"))
        assertNull(fewestTaps(app, "pay", "home"))
    }

    @Test fun trees() {
        val root = Box("screen", Box("header", Box("logo"), Box("title")), Box("list", Box("card")))
        assertEquals("header", smallestBoxWith(root, "logo", "title")?.id)
        assertEquals("screen", smallestBoxWith(root, "logo", "card")?.id)
        assertEquals("list", smallestBoxWith(root, "list", "card")?.id)
    }

    @Test fun `topological sort`() {
        assertEquals(listOf("log", "crash", "network"), startOrder(mapOf("network" to listOf("log", "crash"), "crash" to listOf("log"))))
        assertNull(startOrder(mapOf("a" to listOf("b"), "b" to listOf("a"))))
    }

    @Test fun intervals() {
        assertEquals(listOf(1..6, 8..10), merge(listOf(8..10, 1..3, 2..6)))
        assertEquals(listOf(1..9), merge(listOf(1..9, 2..3))) // needs the maxOf
    }

    @Test fun backtracking() = assertEquals(listOf(listOf(2, 3), listOf(5)), bundles(listOf(2, 3, 5, 9), 5))

    @Test fun dp() {
        assertEquals(2, fewestCoins(listOf(1, 3, 4), 6)) // greedy would take 4 + 1 + 1
        assertNull(fewestCoins(listOf(4), 6))
        assertEquals(0, fewestCoins(listOf(4), 0))
    }

    @Test fun `union-find`() {
        val friends = Groups(5)
        friends.join(0, 1); friends.join(1, 2); friends.join(3, 4)
        assertEquals(false, friends.join(0, 2))
        assertEquals(2, friends.count)
    }
}
