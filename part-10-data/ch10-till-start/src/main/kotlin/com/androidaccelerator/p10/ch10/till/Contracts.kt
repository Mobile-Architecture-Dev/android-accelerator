package com.androidaccelerator.p10.ch10.till

/** One attempt to pay. It's saved before anything leaves the phone. */
data class Attempt(val orderId: String, val key: String, val cents: Long, val state: State)

sealed interface State {
    /** Under way, or no answer yet. Nobody knows whether money has moved. */
    data object Open : State
    data class Paid(val receipt: String) : State
    data class Declined(val reason: String) : State
}

/** Survives a restart. Knows the latest attempt for each order. */
interface AttemptStore {
    fun latest(orderId: String): Attempt?
    fun open(): List<Attempt>
    fun save(attempt: Attempt)
}

/** Both throw an IOException if there's no answer. That doesn't mean that nothing happened. */
interface Gateway {
    /** The same [key] twice: the same answer, and the money moves once. */
    suspend fun charge(key: String, cents: Long): State
    /** null: never heard of that key. */
    suspend fun status(key: String): State?
}

sealed interface Screen {
    data class Paid(val receipt: String) : Screen
    data class Declined(val reason: String) : Screen
    /** "We're checking your payment." No red, and no "Try again" button. */
    data object Checking : Screen
}
