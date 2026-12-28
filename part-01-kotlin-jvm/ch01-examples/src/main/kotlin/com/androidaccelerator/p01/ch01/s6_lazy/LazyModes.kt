package com.androidaccelerator.p01.ch01.s6_lazy

import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** Several threads read the same `lazy` at the same moment, with a slow lambda that creates a new object. */
fun raceLazy(mode: LazyThreadSafetyMode, threads: Int = 8): LazyRace {
    val runs = AtomicInteger()
    val holder = lazy(mode) {
        runs.incrementAndGet()
        Thread.sleep(50)
        Any()
    }
    val startLine = CyclicBarrier(threads)
    val seen = Collections.synchronizedSet(Collections.newSetFromMap(IdentityHashMap<Any, Boolean>()))
    val workers = List(threads) {
        thread {
            startLine.await()
            seen += holder.value
        }
    }
    workers.forEach { it.join() }
    return LazyRace(runs.get(), seen.size)
}

data class LazyRace(val lambdaRuns: Int, val distinctObjects: Int)

fun main() {
    for (mode in LazyThreadSafetyMode.entries) println("$mode ${raceLazy(mode)}")
}
