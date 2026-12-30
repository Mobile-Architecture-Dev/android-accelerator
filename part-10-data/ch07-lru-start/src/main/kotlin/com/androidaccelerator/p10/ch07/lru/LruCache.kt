package com.androidaccelerator.p10.ch07.lru

/** A cache that never forgets. That's called a leak. */
class LruCache<K : Any, V : Any>(
    private val maxSize: Long,
    private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 },
    private val onRemoved: (K, V) -> Unit = { _, _ -> },
    private val sizeOf: (K, V) -> Long = { _, _ -> 1 },
) {
    // TODO 1: a HashMap finds. A doubly linked list knows the order. Write both by hand
    // TODO 2: sizeOf, and pushing out until it fits
    // TODO 3: ttlMillis
    // TODO 4: threads. And don't call onRemoved while you hold the lock
    private val map = HashMap<K, V>()
    val size: Long get() = map.size.toLong()
    fun get(key: K): V? = map[key]
    fun put(key: K, value: V, ttlMillis: Long = Long.MAX_VALUE) { map[key] = value }
}
