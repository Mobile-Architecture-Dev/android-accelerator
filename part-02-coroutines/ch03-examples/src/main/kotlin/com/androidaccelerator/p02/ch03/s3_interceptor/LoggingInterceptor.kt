package com.androidaccelerator.p02.ch03.s3_interceptor

import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.Continuation
import kotlin.coroutines.ContinuationInterceptor

/** Runs every piece of a coroutine through [post], like a dispatcher does. */
class PostingInterceptor(private val post: (Runnable) -> Unit) :
    AbstractCoroutineContextElement(ContinuationInterceptor), ContinuationInterceptor {

    override fun <T> interceptContinuation(continuation: Continuation<T>): Continuation<T> =
        object : Continuation<T> {
            override val context = continuation.context
            override fun resumeWith(result: Result<T>) = post { continuation.resumeWith(result) }
        }
}
