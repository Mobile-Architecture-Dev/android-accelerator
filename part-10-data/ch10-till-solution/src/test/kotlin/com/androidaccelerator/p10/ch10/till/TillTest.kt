package com.androidaccelerator.p10.ch10.till

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

class TillTest {
    private class Memory : AttemptStore {
        val all = linkedMapOf<String, Attempt>()
        override fun latest(orderId: String) = all.values.lastOrNull { it.orderId == orderId }
        override fun open() = all.values.filter { it.state == State.Open }
        override fun save(attempt: Attempt) { all[attempt.key] = attempt }
    }
    private class Bank : Gateway {
        val known = mutableMapOf<String, State>(); var moved = 0L; val keys = mutableListOf<String>(); var loseRequests = 0; var loseAnswers = 0; var limit = Long.MAX_VALUE; var onCharge: () -> Unit = {}
        override suspend fun charge(key: String, cents: Long): State {
            keys += key; onCharge(); delay(100); if (loseRequests > 0) { loseRequests--; throw IOException("no way there") }
            val answer = known.getOrPut(key) { if (cents > limit) State.Declined("limit") else { moved += cents; State.Paid("receipt-$key") } }
            if (loseAnswers > 0) { loseAnswers--; throw IOException("no way back") }
            return answer
        }
        override suspend fun status(key: String): State? { delay(50); if (loseAnswers > 0) { loseAnswers--; throw IOException("still nothing") }; return known[key] }
    }
    private val store = Memory(); private val bank = Bank(); private var n = 0
    private fun till() = Till(store, bank) { "k${++n}" }
    private val till = till()

    @Test fun `1 a good day`() = runTest { assertEquals(Screen.Paid("receipt-k1"), till.pay("o1", 500)); assertEquals(500, bank.moved) }

    @Test fun `2 the thumb is faster than the network`() = runTest { val screens = List(5) { async { till.pay("o1", 500) } }.awaitAll(); assertEquals(500, bank.moved); assertEquals(1, bank.keys.size); assertEquals(1, screens.toSet().size) }

    @Test fun `3 no answer isn't a no`() = runTest { bank.loseAnswers = 1; assertEquals(Screen.Checking, till.pay("o1", 500)); assertEquals(State.Open, store.latest("o1")!!.state) }

    @Test fun `4 the money had moved, and the second tap finds out`() = runTest { bank.loseAnswers = 1; till.pay("o1", 500); assertIs<Screen.Paid>(till.pay("o1", 500)); assertEquals(500, bank.moved) }

    @Test fun `5 it never got there, so once more with the same key`() = runTest { bank.loseRequests = 1; assertEquals(Screen.Checking, till.pay("o1", 500)); assertIs<Screen.Paid>(till.pay("o1", 500)); assertEquals(listOf("k1", "k1"), bank.keys) }

    @Test fun `6 the app dies in the middle`() = runTest { bank.loseAnswers = 1; till.pay("o1", 500); assertEquals(listOf("o1" to Screen.Paid("receipt-k1")), till().checkOpen()); assertEquals(500, bank.moved); assertEquals(emptyList(), till().checkOpen()) }

    @Test fun `7 first write it down, then send it`() = runTest { var saved: Attempt? = null; bank.onCharge = { saved = store.latest("o1") }; till.pay("o1", 500); assertEquals(Attempt("o1", "k1", 500, State.Open), saved) }

    @Test fun `8 a no is a no, and the next try is a new one`() = runTest { bank.limit = 100; assertEquals(Screen.Declined("limit"), till.pay("o1", 500)); bank.limit = 1_000; assertIs<Screen.Paid>(till.pay("o1", 500)); assertEquals(listOf("k1", "k2"), bank.keys) }

    @Test fun `9 leaving the screen changes nothing`() = runTest { val job = launch { till.pay("o1", 500) }; delay(50); job.cancelAndJoin(); assertIs<State.Paid>(store.latest("o1")!!.state) }

    @Test fun `10 another order is another payment`() = runTest { till.pay("o1", 500); till.pay("o2", 500); till.pay("o1", 500); assertEquals(1_000, bank.moved) }
}
