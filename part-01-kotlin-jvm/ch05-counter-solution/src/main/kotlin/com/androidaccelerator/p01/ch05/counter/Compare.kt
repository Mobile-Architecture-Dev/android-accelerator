package com.androidaccelerator.p01.ch05.counter

import kotlin.system.measureTimeMillis

/** A rough comparison, not a benchmark: ./gradlew -q :part-01-kotlin-jvm:ch05-counter-solution:compare */
fun main() {
    val counters = listOf(::BrokenCounter, ::SynchronizedCounter, ::LockCounter, ::AtomicCounter, ::ConfinedCounter)
    for (new in counters) {
        hammer(new(), perThread = 200_000)              // warm-up
        val counter = new()
        val ms = measureTimeMillis { hammer(counter, perThread = 1_000_000) }
        println("%-20s %9d of 4000000 in %4d ms".format(counter::class.simpleName, counter.value(), ms))
        (counter as? AutoCloseable)?.close()
    }
    kotlin.system.exitProcess(0)
}
