package com.androidaccelerator.p21.ch07.payonce

/** What's written down on the phone before anything is sent. It survives everything. */
data class Attempt(val key: String, val orderId: String, val cents: Long)

/** Survives the death of the process. In an app: a table in Room. */
class Notebook {
    var attempt: Attempt? = null
}

enum class Answer { PAID, DECLINED, PENDING, UNKNOWN_KEY }

/** The connection broke. Did the server get it? Nobody knows. */
class NoAnswer : Exception()

interface PaymentServer {
    /** The same key twice means the same payment. */
    fun pay(attempt: Attempt): Answer

    fun status(key: String): Answer
}

sealed interface Screen {
    data object Ready : Screen
    data class Paid(val orderId: String) : Screen
    data class Declined(val orderId: String) : Screen

    /** "We're checking your payment. You don't have to do anything." */
    data object Checking : Screen
}
