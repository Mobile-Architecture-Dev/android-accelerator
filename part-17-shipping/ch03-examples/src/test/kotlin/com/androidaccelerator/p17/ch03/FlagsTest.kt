package com.androidaccelerator.p17.ch03

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlagsTest {
    @Test fun `nonsense from the server becomes the default`() {
        val now = Snapshot(mapOf("new_checkout" to "yes!!", "page_size" to "100000"))
        assertEquals(false, now[ShopFlags.newCheckout])
        assertEquals(20, now[ShopFlags.pageSize])
        assertEquals(true, now[ShopFlags.mapsEnabled]) // Not there at all.
    }

    @Test fun `asking twice gives two answers, if there's no snapshot`() {
        val live = mutableMapOf("new_checkout" to "false")
        fun ask() = ShopFlags.newCheckout.read(live["new_checkout"])
        val cart = if (ask()) "new cart" else "old cart"
        live["new_checkout"] = "true" // The fetch comes back at exactly this moment.
        val payment = if (ask()) "new payment" else "old payment"
        assertEquals("old cart + new payment", "$cart + $payment") // Nobody has ever tested this.
    }

    @Test fun `with a snapshot, a session is consistent`() {
        val live = mutableMapOf("new_checkout" to "false")
        val session = Snapshot(live.toMap())
        live["new_checkout"] = "true"
        assertEquals(false, session[ShopFlags.newCheckout])
        assertEquals(true, Snapshot(live.toMap())[ShopFlags.newCheckout])
    }

    @Test fun `flags have a best-before date`() {
        assertEquals(emptyList(), rotten(ShopFlags.all, LocalDate.of(2027, 2, 1)))
        assertEquals(listOf("new_checkout"), rotten(ShopFlags.all, LocalDate.of(2027, 4, 1)).map { it.key })
    }

    @Test fun `pairs instead of everything`() {
        for (n in listOf(5, 10, 20)) {
            val tests = pairwise(n)
            for (a in 0 until n) for (b in a + 1 until n)
                assertEquals(4, tests.map { it[a] to it[b] }.toSet().size)
            println("$n flags: all combinations ${1L shl n}, all pairs ${tests.size}")
            assertTrue(tests.size < 20)
        }
    }
}
