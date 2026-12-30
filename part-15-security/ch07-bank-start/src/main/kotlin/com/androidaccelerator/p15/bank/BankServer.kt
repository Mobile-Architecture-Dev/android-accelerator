package com.androidaccelerator.p15.bank

import java.util.UUID

/** Plays the server, so that the lab works without one. */
object BankServer {
    private val sessions = mutableMapOf<String, String>()

    fun login(user: String, password: String): String? =
        if (user == "ada" && password == "lovelace") UUID.randomUUID().toString().also { sessions[it] = user } else null

    fun transfer(token: String?, iban: String, cents: Long): Boolean = token in sessions && cents > 0 && iban.length > 10
}
