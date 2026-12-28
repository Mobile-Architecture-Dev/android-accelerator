package com.androidaccelerator.p02.ch06.s1_mutex

/** A server. Every call takes a moment. */
interface Bank {
    suspend fun balance(): Int
    suspend fun setBalance(cents: Int)
}
