package com.androidaccelerator.p02.ch03.main

import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.resume

/** The core of `Dispatchers.Main`, in a few lines. */
class MiniMainDispatcher(private val immediate: Boolean) : CoroutineDispatcher() {
    private val handler = Handler.createAsync(Looper.getMainLooper())

    override fun isDispatchNeeded(context: CoroutineContext): Boolean =
        !immediate || Looper.myLooper() != handler.looper

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        handler.post(block)
    }

    fun resumeAfterDelay(millis: Long, continuation: CancellableContinuation<Unit>) {
        val block = Runnable { continuation.resume(Unit) }
        handler.postDelayed(block, millis)
        continuation.invokeOnCancellation { handler.removeCallbacks(block) }
    }
}
