package com.androidaccelerator.p02.ch03.mini

import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.Continuation
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.createCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/** A running coroutine and, later, its result. */
class Deferred<T>(override val context: CoroutineContext) : Continuation<T> {
    private var result: Result<T>? = null
    private val waiting = mutableListOf<Continuation<T>>()

    /** The coroutine has ended: remember the result, and wake up everybody who waits. */
    override fun resumeWith(result: Result<T>) {
        this.result = result
        waiting.forEach { it.resumeWith(result) }
    }

    suspend fun await(): T {
        val finished = result ?: return suspendCoroutine { waiting += it }
        return finished.getOrThrow()
    }
}

/** The dispatcher: turns each `resume` into a task of the loop. */
private class LoopDispatcher(private val loop: EventLoop) :
    AbstractCoroutineContextElement(ContinuationInterceptor), ContinuationInterceptor {

    override fun <T> interceptContinuation(continuation: Continuation<T>) =
        Continuation<T>(continuation.context) { result ->
            loop.post { continuation.resumeWith(result) }
        }
}

/** Starts [block] as a coroutine. Every piece of it runs as a task of this loop. */
fun <T> EventLoop.go(block: suspend () -> T): Deferred<T> {
    val deferred = Deferred<T>(LoopDispatcher(this))
    block.createCoroutine(completion = deferred).resume(Unit)
    return deferred
}

/** Suspends the coroutine. The loop stays free. */
suspend fun EventLoop.sleep(millis: Long): Unit = suspendCoroutine { continuation ->
    post(millis) { continuation.resume(Unit) }
}
