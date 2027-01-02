package com.androidaccelerator.p22.ch01.plain

import kotlin.test.Test
import kotlin.test.assertEquals

class PlainTest {
    private val thread = listOf(
        Comment(1, "Which tea?", listOf(Comment(2, "Green", listOf(Comment(3, "Mint!"))), Comment(4, "Coffee"))),
        Comment(5, "First"),
    )

    @Test fun `a hit keeps everybody above it`() =
        assertEquals(listOf(Comment(1, "Which tea?", listOf(Comment(2, "Green", listOf(Comment(3, "Mint!")))))), search(thread, "mint"))

    @Test fun `a hit doesn't keep the replies below it`() =
        assertEquals(listOf(Comment(1, "Which tea?")), search(thread, "TEA"))

    @Test fun `no hit, no comments`() = assertEquals(emptyList(), search(thread, "cocoa"))

    private fun at(hour: Int, minute: Int = 0) = hour * 60 + minute
    private val day = at(9)..at(17)

    @Test fun `the gap that suits both`() = assertEquals(
        listOf(at(10)..at(11), at(12)..at(17)),
        freeFor(listOf(listOf(at(9)..at(10)), listOf(at(11)..at(12))), day, 60),
    )

    @Test fun `a short meeting inside a long one`() =
        assertEquals(listOf(at(14)..at(17)), freeFor(listOf(listOf(at(9)..at(14)), listOf(at(10)..at(11))), day, 30))

    @Test fun `before, after, and around the day`() {
        assertEquals(listOf(at(10)..at(17)), freeFor(listOf(listOf(at(7)..at(10), at(18)..at(19))), day, 30))
        assertEquals(emptyList(), freeFor(listOf(listOf(at(8)..at(18))), day, 30))
    }

    @Test fun `nobody is busy`() = assertEquals(listOf(day), freeFor(emptyList(), day, 30))

    @Test fun `too short is no gap`() =
        assertEquals(emptyList(), freeFor(listOf(listOf(at(9)..at(12), at(12, 20)..at(17))), day, 30))

    @Test fun `charts with a tie`() {
        val charts = Charts(1000)
        listOf("rain", "sun", "rain", "sun", "fog").forEachIndexed { i, t -> charts.play(t, i.toLong()) }
        assertEquals(listOf("rain", "sun"), charts.top(2, 10))
        assertEquals(listOf("rain", "sun", "fog"), charts.top(9, 10))
    }

    @Test fun `old plays don't count any more`() {
        val charts = Charts(1000)
        charts.play("rain", 0); charts.play("rain", 1); charts.play("sun", 500)
        assertEquals(listOf("rain"), charts.top(1, 999))
        assertEquals(listOf("rain", "sun"), charts.top(2, 1000))
        assertEquals(listOf("sun"), charts.top(2, 1001))
        assertEquals(emptyList(), charts.top(2, 1500))
    }
}
