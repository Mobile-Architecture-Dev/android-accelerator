package com.androidaccelerator.p18.ch05

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class MatrixTest {
    private val axes = mapOf(
        "Android" to listOf("6", "8", "10", "12", "14", "17"),
        "Kotlin" to listOf("2.2", "2.3", "2.4"),
        "AGP" to listOf("8.13", "9.0", "9.5"),
        "R8" to listOf("off", "full mode"),
        "coroutines" to listOf("1.9", "1.10", "1.11"),
    )

    @Test
    fun `everything, and the corners`() {
        println("everything: ${everything(axes).size}, corners: ${corners(axes).size}")
        assertEquals(324, everything(axes).size)
        assertEquals(12, corners(axes).size)
    }

    @Test
    fun `the corners contain the old phone in a new app, and the new phone in an old app`() {
        assertContains(corners(axes), mapOf("Android" to "6", "Kotlin" to "2.4", "AGP" to "9.5", "R8" to "full mode", "coroutines" to "1.11"))
        assertContains(corners(axes), mapOf("Android" to "17", "Kotlin" to "2.2", "AGP" to "8.13", "R8" to "off", "coroutines" to "1.9"))
    }
}
