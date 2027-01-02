package com.androidaccelerator.p21.ch12.sharing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

class SharedLoads<K : Any, V>(
    private val scope: CoroutineScope,
    private val load: suspend (K) -> V,
) : Sharing<K, V> {
    private class Entry<V>(val result: Deferred<Result<V>>, var waiting: Int = 0)

    private val lock = Any()
    private val entries = mutableMapOf<K, Entry<V>>()
    override val running: Int get() = synchronized(lock) { entries.size }

    override suspend fun get(key: K): V {
        val entry = join(key)
        try {
            return entry.result.await().getOrThrow()
        } finally {
            leave(key, entry)
        }
    }

    private fun join(key: K): Entry<V> = synchronized(lock) {
        entries.getOrPut(key) {
            Entry(scope.async(start = CoroutineStart.LAZY) { runCatching { load(key) } })
        }.also { it.waiting++ }
    }

    /** The last one turns off the light. */
    private fun leave(key: K, entry: Entry<V>) = synchronized(lock) {
        entry.waiting--
        if (entry.waiting > 0) return@synchronized
        if (entries[key] === entry) entries.remove(key)
        entry.result.cancel()
    }
}
