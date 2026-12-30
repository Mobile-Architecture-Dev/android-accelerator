package com.androidaccelerator.p15.bank

data class Event(val name: String, val values: Map<String, String>)

class Telemetry(private val send: (Event) -> Unit) {
    fun transferDone(user: String, iban: String, cents: Long) {
        // Which question do we want to answer? "How large are transfers, roughly?" Then that's what we send.
        val size = when { cents < 10_000 -> "small"; cents < 100_000 -> "medium"; else -> "large" }
        send(Event("transfer_done", mapOf("size" to size, "country" to iban.take(2))))
    }
}
