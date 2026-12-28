package com.androidaccelerator.p02.ch03.mini

/** A running coroutine and, later, its result. */
class Deferred<T> {
    suspend fun await(): T = TODO("Return the result, or suspend until it's there")
}

/** Starts [block] as a coroutine. Every piece of it runs as a task of this loop. */
fun <T> EventLoop.go(block: suspend () -> T): Deferred<T> = TODO("createCoroutine")

/** Suspends the coroutine. The loop stays free. */
suspend fun EventLoop.sleep(millis: Long): Unit = TODO("suspendCoroutine and post")
