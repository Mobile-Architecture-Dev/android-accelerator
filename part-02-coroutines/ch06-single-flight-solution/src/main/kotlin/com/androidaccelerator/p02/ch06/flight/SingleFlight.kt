package com.androidaccelerator.p02.ch06.flight

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Loads the value for a key. Callers who come while it's loading share the request. */
class SingleFlight<K, V>(private val scope: CoroutineScope, private val load: suspend (K) -> V) {
    private val mutex = Mutex()
    private val running = mutableMapOf<K, Deferred<V>>()

    suspend fun get(key: K): V {
        val request = mutex.withLock { running.getOrPut(key) { start(key) } }
        return request.await()                       // outside the lock
    }

    private fun start(key: K): Deferred<V> = scope.async {
        try {
            load(key)
        } finally {
            withContext(NonCancellable) { mutex.withLock { running -= key } }
        }
    }
}
