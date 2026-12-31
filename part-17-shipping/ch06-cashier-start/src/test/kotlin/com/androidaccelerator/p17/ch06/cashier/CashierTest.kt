package com.androidaccelerator.p17.ch06.cashier

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CashierTest {
    private class FakePlay : Play {
        val shelf = mutableMapOf<String, PlaySubscription>()
        val acknowledged = mutableListOf<String>()
        var questions = 0
        override fun get(token: String) = shelf[token].also { questions++ }
        override fun acknowledge(token: String) {
            acknowledged += token
            shelf[token]?.let { shelf[token] = it.copy(acknowledged = true) }
        }
    }

    private val play = FakePlay()
    private val books = object : Books {
        override val entries = mutableMapOf<String, Entry>()
        override val messages = mutableSetOf<String>()
    }
    private val cashier: Cashier = MyCashier(play, books)
    private fun set(token: String, state: PlayState, expires: Long = 100) {
        play.shelf[token] = PlaySubscription(state, expires, "ada", play.shelf[token]?.acknowledged ?: false)
    }

    @Test fun `1 paid, checked, come in - and acknowledged once`() {
        set("t1", PlayState.ACTIVE)
        assertTrue(cashier.onPurchase("ada", "t1"))
        cashier.onNotification("m1", "t1")
        assertTrue(cashier.mayEnter("ada", now = 50))
        assertEquals(listOf("t1"), play.acknowledged)
    }

    @Test fun `2 an invented token opens nothing`() {
        assertFalse(cashier.onPurchase("eve", "made-up"))
        assertFalse(cashier.mayEnter("eve", now = 50))
    }

    @Test fun `3 pending is a promise, and not money`() {
        set("t1", PlayState.PENDING)
        assertFalse(cashier.onPurchase("ada", "t1"))
        assertEquals(emptyList(), play.acknowledged)
        set("t1", PlayState.ACTIVE); cashier.onNotification("m1", "t1")
        assertTrue(cashier.mayEnter("ada", now = 50))
        assertEquals(listOf("t1"), play.acknowledged)
    }

    @Test fun `4 the app was closed too early - the notification is enough`() {
        set("t1", PlayState.ACTIVE)
        cashier.onNotification("m1", "t1")
        assertTrue(cashier.mayEnter("ada", now = 50))
    }

    @Test fun `5 the card has expired - first patience, then the door`() {
        set("t1", PlayState.ACTIVE); cashier.onPurchase("ada", "t1")
        set("t1", PlayState.IN_GRACE_PERIOD, expires = 110); cashier.onNotification("m1", "t1")
        assertTrue(cashier.mayEnter("ada", now = 105))
        set("t1", PlayState.ON_HOLD, expires = 90); cashier.onNotification("m2", "t1")
        assertFalse(cashier.mayEnter("ada", now = 111))
    }

    @Test fun `6 canceled means - until the end of what's paid`() {
        set("t1", PlayState.ACTIVE); cashier.onPurchase("ada", "t1")
        set("t1", PlayState.CANCELED); cashier.onNotification("m1", "t1")
        assertTrue(cashier.mayEnter("ada", now = 99))
        assertFalse(cashier.mayEnter("ada", now = 100))
    }

    @Test fun `7 refunded - out at once`() {
        set("t1", PlayState.ACTIVE); cashier.onPurchase("ada", "t1")
        set("t1", PlayState.EXPIRED); cashier.onNotification("m1", "t1")
        assertFalse(cashier.mayEnter("ada", now = 50))
    }

    @Test fun `8 the same message three times costs one question`() {
        set("t1", PlayState.ACTIVE)
        repeat(3) { cashier.onNotification("m1", "t1") }
        assertEquals(1, play.questions)
    }

    @Test fun `9 Ada's receipt doesn't work for Bob`() {
        set("t1", PlayState.ACTIVE); cashier.onPurchase("ada", "t1")
        assertFalse(cashier.onPurchase("bob", "t1"))
        assertFalse(cashier.mayEnter("bob", now = 50))
        assertTrue(cashier.mayEnter("ada", now = 50))
    }

    @Test fun `10 after an upgrade, the old purchase is worth nothing`() {
        set("t1", PlayState.ACTIVE); cashier.onPurchase("ada", "t1")
        play.shelf["t2"] = PlaySubscription(PlayState.PENDING, 200, "ada", replaces = "t1")
        cashier.onPurchase("ada", "t2")
        assertTrue(cashier.mayEnter("ada", now = 50)) // The new one isn't paid yet, but the old one is.
        play.shelf["t2"] = PlaySubscription(PlayState.ACTIVE, 200, "ada", replaces = "t1")
        cashier.onNotification("m1", "t2")
        assertEquals(setOf("t2"), books.entries.keys)
    }
}
