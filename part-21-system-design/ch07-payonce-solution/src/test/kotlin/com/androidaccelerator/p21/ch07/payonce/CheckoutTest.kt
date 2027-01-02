package com.androidaccelerator.p21.ch07.payonce

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CheckoutTest {
    /** Keeps the books like a real one: one key, one charge. And it can lose requests and answers. */
    private class Bank : PaymentServer {
        val charges = mutableMapOf<String, Long>()
        val declined = mutableSetOf<String>()
        var loseRequest = false
        var loseAnswer = false
        var nextIsDeclined = false
        var pending = false

        override fun pay(attempt: Attempt): Answer {
            if (loseRequest) throw NoAnswer()
            if (nextIsDeclined) declined += attempt.key else charges[attempt.key] = attempt.cents
            if (loseAnswer) throw NoAnswer()
            return status(attempt.key)
        }

        override fun status(key: String): Answer = when {
            loseRequest -> throw NoAnswer()
            key in declined -> Answer.DECLINED
            key !in charges -> Answer.UNKNOWN_KEY
            pending -> Answer.PENDING
            else -> Answer.PAID
        }
    }

    private val bank = Bank()
    private val notebook = Notebook()
    private var keys = 0
    private fun app() = Checkout(notebook, bank) { "key-${++keys}" }

    @Test fun `a good day`() {
        val app = app()
        app.onPayTapped("o1", 4_500)
        assertEquals(Screen.Paid("o1"), app.screen)
        assertEquals(4_500, bank.charges.values.single())
    }

    @Test fun `no answer is not a no`() {
        bank.loseAnswer = true
        val app = app()
        app.onPayTapped("o1", 4_500)
        assertEquals(Screen.Checking, app.screen)
    }

    @Test fun `an impatient second tap doesn't charge twice`() {
        bank.loseAnswer = true
        val app = app()
        app.onPayTapped("o1", 4_500)
        bank.loseAnswer = false
        app.onPayTapped("o1", 4_500)
        assertEquals(Screen.Paid("o1"), app.screen)
        assertEquals(1, bank.charges.size)
    }

    @Test fun `the process dies, and the new one finds out what happened`() {
        bank.loseAnswer = true
        app().onPayTapped("o1", 4_500)
        bank.loseAnswer = false
        val reborn = app()
        reborn.resume()
        assertEquals(Screen.Paid("o1"), reborn.screen)
        assertEquals(1, bank.charges.size)
    }

    @Test fun `the request never arrived, so it's sent again with the same key`() {
        bank.loseRequest = true
        app().onPayTapped("o1", 4_500)
        bank.loseRequest = false
        val reborn = app()
        reborn.resume()
        assertEquals(Screen.Paid("o1"), reborn.screen)
        assertEquals(setOf("key-1"), bank.charges.keys)
    }

    @Test fun `pending stays pending, until it isn't any more`() {
        bank.pending = true
        val app = app()
        app.onPayTapped("o1", 4_500)
        assertEquals(Screen.Checking, app.screen)
        assertNotNull(notebook.attempt)
        bank.pending = false
        app.resume()
        assertEquals(Screen.Paid("o1"), app.screen)
    }

    @Test fun `after a clear no, a new try gets a new key`() {
        bank.nextIsDeclined = true
        val app = app()
        app.onPayTapped("o1", 4_500)
        assertEquals(Screen.Declined("o1"), app.screen)
        bank.nextIsDeclined = false
        app.onPayTapped("o1", 4_500)
        assertEquals(Screen.Paid("o1"), app.screen)
        assertEquals(setOf("key-2"), bank.charges.keys)
    }

    @Test fun `after success, the notebook is empty`() {
        val app = app()
        app.onPayTapped("o1", 4_500)
        assertNull(notebook.attempt)
        app.onPayTapped("o2", 900)
        assertEquals(2, bank.charges.size)
    }

    @Test fun `without an open payment, resuming does nothing`() {
        val app = app()
        app.resume()
        assertEquals(Screen.Ready, app.screen)
        app.onPayTapped("o1", 100)
        assertEquals(1, bank.charges.size)
    }
}
