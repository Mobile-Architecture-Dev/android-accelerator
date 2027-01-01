package com.example.city.pay

import com.example.city.net.Net

/** We need to know who's paying. We don't care how the app finds out. */
fun interface Session { fun userId(): String }

class Pay(private val net: Net, private val session: Session) {
    fun pay(): String = "pay: " + net.get("/pay/" + session.userId())
}
