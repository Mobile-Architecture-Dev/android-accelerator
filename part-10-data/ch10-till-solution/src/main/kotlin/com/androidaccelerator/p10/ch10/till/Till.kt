package com.androidaccelerator.p10.ch10.till

import java.io.IOException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class Till(private val store: AttemptStore, private val gateway: Gateway, private val newKey: () -> String) {
    private val oneAtATime = Mutex()

    /** Every tap on "Pay" ends up here, also the second one. */
    suspend fun pay(orderId: String, cents: Long): Screen = oneAtATime.withLock {
        val last = store.latest(orderId)
        when (last?.state) {
            is State.Paid -> last.toScreen()                    // paid is paid
            State.Open -> settle(last)                          // 👈 first find out about the old one. No new key!
            is State.Declined, null -> settle(Attempt(orderId, newKey(), cents, State.Open), isNew = true)
        }
    }

    /** At the start of the app, and from a worker: what became of the ones without an answer? */
    suspend fun checkOpen(): List<Pair<String, Screen>> = oneAtATime.withLock { store.open().map { it.orderId to settle(it) } }

    private suspend fun settle(attempt: Attempt, isNew: Boolean = false): Screen = withContext(NonCancellable) { // leaving the screen doesn't stop it
        store.save(attempt)                                     // 👈 before the request, so that a crash can't lose the key
        try {
            val known = if (isNew) null else gateway.status(attempt.key)
            val answer = known ?: gateway.charge(attempt.key, attempt.cents)
            attempt.copy(state = answer).also(store::save).toScreen()
        } catch (e: IOException) {
            Screen.Checking                                     // it stays Open. "Failed" would be a guess
        }
    }

    private fun Attempt.toScreen(): Screen = when (val s = state) {
        is State.Paid -> Screen.Paid(s.receipt)
        is State.Declined -> Screen.Declined(s.reason)
        State.Open -> Screen.Checking
    }
}
