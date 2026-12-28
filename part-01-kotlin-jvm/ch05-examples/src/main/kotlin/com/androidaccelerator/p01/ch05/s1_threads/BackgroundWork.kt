package com.androidaccelerator.p01.ch05.s1_threads

import kotlin.concurrent.thread

fun threadNames(): List<String> {
    val names = mutableListOf(Thread.currentThread().name)
    val worker = thread(name = "receipt-loader") {
        names += Thread.currentThread().name
    }
    worker.join()                               // 👈 blocks this thread until the worker is done
    return names
}
