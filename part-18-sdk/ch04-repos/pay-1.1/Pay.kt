package com.example.city.pay

import com.example.city.net.Net

fun interface Session { fun userId(): String }

class Pay(private val net: Net, private val session: Session) {
    fun pay(): String = "pay: " + net.get("/pay/" + session.userId(), seconds = 5)
}
