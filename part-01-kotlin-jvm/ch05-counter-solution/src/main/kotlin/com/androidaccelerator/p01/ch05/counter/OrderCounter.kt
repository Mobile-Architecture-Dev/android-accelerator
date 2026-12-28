package com.androidaccelerator.p01.ch05.counter

import java.util.concurrent.CyclicBarrier
import kotlin.concurrent.thread

interface OrderCounter {
    fun increment()
    fun value(): Int
}

class BrokenCounter : OrderCounter {
    private var count = 0
    override fun increment() { count++ }
    override fun value(): Int = count
}

/** Lets [threads] threads call increment() [perThread] times each, all starting together. */
fun hammer(counter: OrderCounter, threads: Int = 4, perThread: Int = 100_000): Int {
    val start = CyclicBarrier(threads)
    List(threads) { n ->
        thread(name = "cook-$n") {
            start.await()
            repeat(perThread) { counter.increment() }
        }
    }.forEach { it.join() }
    return counter.value()
}
