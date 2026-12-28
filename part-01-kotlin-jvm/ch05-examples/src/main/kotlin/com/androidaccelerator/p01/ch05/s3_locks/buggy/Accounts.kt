package com.androidaccelerator.p01.ch05.s3_locks.buggy

class Account(val id: Int, var cents: Long)

fun transfer(from: Account, to: Account, amount: Long) {
    synchronized(from) {
        synchronized(to) {                      // 👈 the order depends on the caller
            from.cents -= amount
            to.cents += amount
        }
    }
}
