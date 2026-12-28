package com.androidaccelerator.p01.ch05.s2_races

import java.util.concurrent.atomic.AtomicReference

class Wallet(private var cents: Long) {
    private val lock = Any()

    fun balance(): Long = synchronized(lock) { cents }

    fun pay(amount: Long): Boolean = synchronized(lock) {
        if (cents < amount) return false
        cents -= amount                         // 👈 check and change under one lock
        true
    }
}

data class Session(val user: String?, val visits: Int)

class SessionHolder {
    private val state = AtomicReference(Session(user = null, visits = 0))
    val current: Session get() = state.get()

    fun onVisit() { state.updateAndGet { it.copy(visits = it.visits + 1) } }
}
