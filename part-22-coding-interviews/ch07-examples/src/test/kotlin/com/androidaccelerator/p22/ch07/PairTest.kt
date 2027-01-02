package com.androidaccelerator.p22.ch07

import kotlin.test.Test
import kotlin.test.assertEquals

class PairTest {
    @Test fun `the draft is right for every example that one thinks of first`() =
        listOf(1, 30, 31, 180, 181, 1440).forEach { assertEquals(price(it), draftPrice(it), "$it minutes") }

    @Test fun `and wrong for the second day`() {
        assertEquals(600, draftPrice(2 * 24 * 60))
        assertEquals(1200, price(2 * 24 * 60))
        assertEquals(700, price(24 * 60 + 1))
    }

    private val grades = listOf(
        Grade("Ana", "r1", 2), Grade("Ben", "r1", 3), Grade("Cleo", "r1", 3),
        Grade("Ana", "r2", 1), Grade("Ben", "r2", 2), Grade("Cleo", "r2", 4),
        Grade("Ana", "r3", 3), Grade("Ben", "r3", 3), Grade("Cleo", "r3", 4),
    )

    @Test fun `who's strict, who's generous, and what to talk about`() {
        assertEquals(listOf("Ana" to -1.17, "Ben" to -0.17, "Cleo" to 1.33), habits(grades).map { it.interviewer to Math.round(it.comparedToOthers * 100) / 100.0 })
        assertEquals(listOf("r2"), worthDiscussing(grades))
    }
}
