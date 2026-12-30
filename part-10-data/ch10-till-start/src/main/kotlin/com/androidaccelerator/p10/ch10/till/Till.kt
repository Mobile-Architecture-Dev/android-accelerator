package com.androidaccelerator.p10.ch10.till

import java.io.IOException

/** It works in the office. */
class Till(private val store: AttemptStore, private val gateway: Gateway, private val newKey: () -> String) {
    // TODO 1: two taps, one payment
    // TODO 2: write down the attempt. When?
    // TODO 3: an IOException isn't "declined"
    // TODO 4: when is it the old key, and when a new one?
    suspend fun pay(orderId: String, cents: Long): Screen = try {
        when (val answer = gateway.charge(newKey(), cents)) {
            is State.Paid -> Screen.Paid(answer.receipt)
            is State.Declined -> Screen.Declined(answer.reason)
            State.Open -> Screen.Checking
        }
    } catch (e: IOException) {
        Screen.Declined("Something went wrong. Please try again.")
    }

    // TODO 5: what became of the ones without an answer?
    suspend fun checkOpen(): List<Pair<String, Screen>> = emptyList()
}
