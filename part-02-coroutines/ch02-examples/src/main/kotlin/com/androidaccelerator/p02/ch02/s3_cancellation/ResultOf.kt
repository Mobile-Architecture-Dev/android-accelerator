package com.androidaccelerator.p02.ch02.s3_cancellation

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** `runCatching` for suspending code: it lets the cancellation of this coroutine through. */
suspend inline fun <T> resultOf(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        currentCoroutineContext().ensureActive()   // it's us: throw
        Result.failure(e)                          // it's somebody else, for example a timeout inside
    } catch (e: Exception) {
        Result.failure(e)
    }
