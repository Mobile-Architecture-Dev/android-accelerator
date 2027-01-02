package com.androidaccelerator.p22.ch02

import kotlin.time.Duration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// The same machines, and this time the library does the work.

/** Producer and consumer: put = send, take = receive. Waiting costs no thread. */
fun <T> buffer(capacity: Int) = Channel<T>(capacity)

/** Event bus */
class FlowBus {
    val events = MutableSharedFlow<Any>(extraBufferCapacity = 64)
    inline fun <reified E : Any> on(): Flow<E> = events.filterIsInstance<E>()
}

/** HandlerThread: one after the other, but on shared threads. */
class Lane(private val scope: CoroutineScope, pool: CoroutineDispatcher) {
    private val one = pool.limitedParallelism(1)
    fun post(work: () -> Unit) = scope.launch(one) { work() }
}

/** Debounce, and cancel the old search at the same time. */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
fun <T, R> Flow<T>.search(quiet: Duration, load: suspend (T) -> R): Flow<R> =
    debounce(quiet).distinctUntilChanged().mapLatest { load(it) }

/** A cache that loads. Per key, only one loads, and the others wait for the result. */
class LoadingCache<K : Any, V : Any>(private val load: suspend (K) -> V) {
    private class Slot<V : Any> { val lock = Mutex(); var value: V? = null }

    private val slots = HashMap<K, Slot<V>>()

    suspend fun get(key: K): V {
        val slot = synchronized(slots) { slots.getOrPut(key) { Slot() } } // short, never suspends
        return slot.lock.withLock { slot.value ?: load(key).also { slot.value = it } }
    }
}
