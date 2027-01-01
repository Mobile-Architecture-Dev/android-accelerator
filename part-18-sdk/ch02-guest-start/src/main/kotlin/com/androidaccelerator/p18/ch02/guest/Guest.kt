package com.androidaccelerator.p18.ch02.guest

import java.util.concurrent.Executor

class Card(val number: String, val cvv: String) {
    override fun toString() = "Card($number, $cvv)"
}

class Order(val id: String, val cents: Long, val card: Card)

sealed interface Result {
    data class Paid(val receipt: String) : Result
    data object Declined : Result
    /** We don't know whether the money moved. The app has to ask its server. */
    data object Unknown : Result
}

interface Session { fun cancel() }

/** What the app lends to us. */
class Host(val main: Executor, val worker: Executor, val log: (String) -> Unit = {})

/** Our server. Every call blocks, and every call can fail. */
interface Bank {
    fun hello()
    /** "approved:<receipt>", "declined", or a word that we'll only invent next year. */
    fun charge(orderId: String, cents: Long, card: Card): String
}

interface PaySdk {
    /** The listener is called at most once, on the main thread, never inside of this call, and never after `cancel`. */
    fun start(order: Order, listener: (Result) -> Unit): Session
}
