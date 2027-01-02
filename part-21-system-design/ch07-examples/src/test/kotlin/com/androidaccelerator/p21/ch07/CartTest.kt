package com.androidaccelerator.p21.ch07

import kotlin.test.Test
import kotlin.test.assertEquals

class CartTest {
    @Test fun `tea on the phone and bread on the tablet are both in the cart`() {
        val merged = merge(base = mapOf("milk" to 1), mine = mapOf("milk" to 1, "tea" to 2), theirs = mapOf("milk" to 1, "bread" to 1))
        assertEquals(mapOf("milk" to 1, "tea" to 2, "bread" to 1), merged)
    }

    @Test fun `deleted here and unchanged there is deleted`() =
        assertEquals(emptyMap(), merge(mapOf("milk" to 1), emptyMap(), mapOf("milk" to 1)))

    @Test fun `one more here, and one more there, are two more`() =
        assertEquals(mapOf("milk" to 3), merge(mapOf("milk" to 1), mapOf("milk" to 2), mapOf("milk" to 2)))

    @Test fun `nobody pays a price that they haven't seen`() {
        val lines = listOf(Line("tea", 2), Line("lamp", 3), Line("cup", 1), Line("mat", 1))
        val shown = mapOf("tea" to 400L, "lamp" to 900L, "cup" to 300L, "mat" to 100L)
        val now = mapOf("tea" to Offer(450, 9), "lamp" to Offer(900, 1), "mat" to Offer(100, 5))
        assertEquals(
            listOf(Change("tea", "the price has changed"), Change("lamp", "only 1 left"), Change("cup", "no longer available")),
            changes(lines, shown, now),
        )
    }
}
