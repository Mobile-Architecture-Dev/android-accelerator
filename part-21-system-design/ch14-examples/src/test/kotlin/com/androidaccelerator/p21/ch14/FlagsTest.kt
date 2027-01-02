package com.androidaccelerator.p21.ch14

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlagsTest {
    private val people = (1..20_000).map { User("user-$it", "IN", 42) }

    @Test fun `ten percent are about ten percent, and growing keeps the old ones in`() {
        fun on(percent: Int) = people.filter { evaluate(Flag("new-cart", listOf(Rule("on", percent))), it) == "on" }.toSet()
        val ten = on(10)
        assertTrue(abs(ten.size - 2_000) < 150, "${ten.size}")
        assertTrue(on(50).containsAll(ten))
    }

    @Test fun `two flags pick different people`() {
        val both = people.count { bucket("a", it.id) < 10 && bucket("b", it.id) < 10 }
        assertTrue(both in 130..270, "$both")
    }

    @Test fun `the first rule that fits decides`() {
        val flag = Flag("pay", listOf(Rule("upi", countries = setOf("IN"), minVersion = 40), Rule("card")))
        assertEquals("upi", evaluate(flag, User("u", "IN", 42)))
        assertEquals("card", evaluate(flag, User("u", "IN", 39)))
        assertEquals("card", evaluate(flag, User("u", "BR", 42)))
    }

    @Test fun `the answer doesn't change while somebody is looking`() {
        val exposures = mutableListOf<String>()
        val client = FlagClient(mapOf("cart" to "old"), mapOf("cart" to "new")) { flag, variant -> exposures += "$flag=$variant" }
        assertEquals(Answer("new", Source.LAST_TIME), client.explain("cart"))
        assertEquals(emptyList(), exposures)
        assertEquals("new", client.get("cart"))
        client.onFetched(mapOf("cart" to "old", "pay" to "upi"))
        assertEquals("new", client.get("cart"))
        assertEquals("upi", client.get("pay"))
        assertEquals("off", client.get("unknown"))
        assertEquals(listOf("cart=new", "pay=upi"), exposures)
    }
}
