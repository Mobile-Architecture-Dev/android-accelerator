package com.androidaccelerator.p02.ch06.s1_mutex.fixed

import com.androidaccelerator.p02.ch06.s1_mutex.Bank
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class Wallet(private val bank: Bank) {
    private val mutex = Mutex()

    /** One payment at a time. The others suspend, and their threads are free. */
    suspend fun pay(cents: Int): Boolean = mutex.withLock {
        val balance = bank.balance()
        if (balance < cents) return@withLock false
        bank.setBalance(balance - cents)
        true
    }
}
