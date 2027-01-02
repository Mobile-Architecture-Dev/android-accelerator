package com.androidaccelerator.p22.ch02

import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/** Least recently used, with an expiry time, and safe for several threads. get and put are O(1). */
class TtlCache<K : Any, V : Any>(
    private val capacity: Int,
    private val ttlMillis: Long,
    private val now: () -> Long = { System.nanoTime() / 1_000_000 }, // 👈 never the wall clock
) {
    private class Entry<V>(val value: V, val storedAt: Long)

    private val lock = Any()
    private val map = LinkedHashMap<K, Entry<V>>(16, 0.75f, true) // true: get() moves to the end

    fun get(key: K): V? = synchronized(lock) {
        val entry = map[key] ?: return null
        if (now() - entry.storedAt < ttlMillis) return entry.value
        map.remove(key)
        null
    }

    fun put(key: K, value: V): Unit = synchronized(lock) {
        map.remove(key)
        map[key] = Entry(value, now())
        if (map.size > capacity) map.remove(map.keys.first())
    }
}

/** Many readers at the same time, one writer. Only worth it if reading really doesn't change anything. */
class Settings {
    private val lock = ReentrantReadWriteLock()
    private val values = HashMap<String, String>()

    fun get(key: String): String? = lock.read { values[key] }
    fun put(key: String, value: String) { lock.write { values[key] = value } }

    /** Look again after getting the write lock: somebody may have been faster. */
    fun getOrPut(key: String, create: () -> String): String {
        get(key)?.let { return it }
        return lock.write { values.getOrPut(key, create) }
    }
}
