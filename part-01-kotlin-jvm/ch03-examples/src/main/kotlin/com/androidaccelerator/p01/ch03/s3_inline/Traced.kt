package com.androidaccelerator.p01.ch03.s3_inline

inline fun <T> traced(name: String, block: () -> T): T {
    val start = System.nanoTime()
    try {
        return block()
    } finally {
        println("$name took ${(System.nanoTime() - start) / 1_000} µs")
    }
}

fun loadProfile(id: String): String = traced("loadProfile") { "Profile $id" }
