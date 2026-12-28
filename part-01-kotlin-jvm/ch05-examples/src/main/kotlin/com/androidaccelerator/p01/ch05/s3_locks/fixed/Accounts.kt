package com.androidaccelerator.p01.ch05.s3_locks.fixed

class Account(val id: Int, var cents: Long)

fun transfer(from: Account, to: Account, amount: Long) {
    val (first, second) = if (from.id < to.id) from to to else to to from
    synchronized(first) {
        synchronized(second) {                  // 👈 always the lower id first
            from.cents -= amount
            to.cents += amount
        }
    }
}
