package com.androidaccelerator.p10.ch07

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** A hundred ask at the same time, one goes. */
class SingleFlight<K : Any, V>(private val scope: CoroutineScope) { // needs a SupervisorJob: one failure stays one
    private val mutex = Mutex()
    private val flights = mutableMapOf<K, Deferred<V>>()

    suspend fun run(key: K, load: suspend () -> V): V = mutex.withLock {
        flights.getOrPut(key) {
            scope.async(start = CoroutineStart.LAZY) { // 👈 in *our* scope: the first asker may leave
                try { load() } finally { mutex.withLock { flights -= key } }
            }
        }
    }.await()
}
