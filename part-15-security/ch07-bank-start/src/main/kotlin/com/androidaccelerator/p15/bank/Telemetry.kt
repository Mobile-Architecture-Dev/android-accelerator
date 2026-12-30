package com.androidaccelerator.p15.bank

import android.util.Log

data class Event(val name: String, val values: Map<String, String>)

class Telemetry(private val send: (Event) -> Unit) {
    fun transferDone(user: String, iban: String, cents: Long) {
        Log.d("Bank", "transfer by $user to $iban: $cents")
        send(Event("transfer_done", mapOf("user" to user, "iban" to iban, "cents" to "$cents")))
    }
}
