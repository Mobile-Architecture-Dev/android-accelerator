package com.androidaccelerator.p19.ch02

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach

fun interface Cancellable {
    fun cancel()
}

/** A flow for Swift: three callbacks in, and something to cancel out. */
class SwiftFlow<T : Any>(private val flow: Flow<T>) {
    fun watch(onEach: (T) -> Unit, onError: (Throwable) -> Unit, onDone: () -> Unit): Cancellable {
        val job = flow
            .onEach { onEach(it) }
            .onCompletion { if (it == null) onDone() }
            .catch { onError(it) }
            .launchIn(CoroutineScope(Dispatchers.Default))
        return Cancellable { job.cancel() }
    }
}

fun Kitchen.trackForSwift(dish: String): SwiftFlow<OrderState> = SwiftFlow(track(dish))
