package com.androidaccelerator.p01.ch05.s6_memorymodel

import java.util.concurrent.CyclicBarrier
import kotlin.concurrent.thread

class PlainKitchen {
    var soupReady = 0
    var steakReady = 0
    var cookASaw = -1
    var cookBSaw = -1
}

class VolatileKitchen {
    @Volatile var soupReady = 0
    @Volatile var steakReady = 0
    var cookASaw = -1
    var cookBSaw = -1
}

/** Runs [first] and [second] at the same time, many times, and counts how often [bothMissed] is true. */
fun <T> countBothMissed(rounds: Int, new: () -> T, first: (T) -> Unit, second: (T) -> Unit, bothMissed: (T) -> Boolean): Int {
    val batch = 2_000
    var count = 0
    repeat(rounds / batch) {
        val kitchens = List(batch) { new() }
        val start = CyclicBarrier(2)
        val a = thread { start.await(); for (k in kitchens) first(k) }
        val b = thread { start.await(); for (k in kitchens) second(k) }
        a.join(); b.join()
        count += kitchens.count(bothMissed)
    }
    return count
}

fun plainRounds(rounds: Int) = countBothMissed(
    rounds, ::PlainKitchen,
    first = { it.soupReady = 1; it.cookASaw = it.steakReady },
    second = { it.steakReady = 1; it.cookBSaw = it.soupReady },
    bothMissed = { it.cookASaw == 0 && it.cookBSaw == 0 },
)

fun volatileRounds(rounds: Int) = countBothMissed(
    rounds, ::VolatileKitchen,
    first = { it.soupReady = 1; it.cookASaw = it.steakReady },
    second = { it.steakReady = 1; it.cookBSaw = it.soupReady },
    bothMissed = { it.cookASaw == 0 && it.cookBSaw == 0 },
)

fun main() {
    val rounds = 4_000_000
    println("plain fields:    both cooks missed it ${plainRounds(rounds)} times in $rounds rounds")
    println("volatile fields: both cooks missed it ${volatileRounds(rounds)} times in $rounds rounds")
}
