package com.androidaccelerator.p02.ch06.s1_mutex.buggy

import com.androidaccelerator.p02.ch06.s1_mutex.Bank

class Wallet(private val bank: Bank) {
    /** Between reading and writing, somebody else can pay, too. */
    suspend fun pay(cents: Int): Boolean {
        val balance = bank.balance()
        if (balance < cents) return false
        bank.setBalance(balance - cents)
        return true
    }
}
