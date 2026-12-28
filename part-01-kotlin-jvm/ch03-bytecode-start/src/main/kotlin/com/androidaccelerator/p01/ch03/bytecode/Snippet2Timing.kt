package com.androidaccelerator.p01.ch03.bytecode

inline fun timed(name: String, block: () -> Unit) {
    val start = System.nanoTime()
    block()
    println("$name: ${System.nanoTime() - start} ns")
}

fun syncOrders() {
    timed("sync") { println("syncing") }
}
