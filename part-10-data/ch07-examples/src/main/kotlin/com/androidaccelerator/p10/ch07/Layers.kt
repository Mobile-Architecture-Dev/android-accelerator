package com.androidaccelerator.p10.ch07

/** One floor. Memory, disk and network all look like this. */
interface Layer<K : Any, V : Any> {
    suspend fun get(key: K): V?
    suspend fun put(key: K, value: V)
    suspend fun remove(key: K)
}

class MapLayer<K : Any, V : Any> : Layer<K, V> {
    val map = mutableMapOf<K, V>()
    override suspend fun get(key: K) = map[key]
    override suspend fun put(key: K, value: V) { map[key] = value }
    override suspend fun remove(key: K) { map -= key }
}

class LayeredCache<K : Any, V : Any>(private val fastToSlow: List<Layer<K, V>>, private val origin: suspend (K) -> V) {
    suspend fun get(key: K): V {
        fastToSlow.forEachIndexed { i, layer ->
            val hit = layer.get(key) ?: return@forEachIndexed
            fastToSlow.take(i).forEach { it.put(key, hit) } // 👈 carry it upstairs, for the next time
            return hit
        }
        return origin(key).also { value -> fastToSlow.asReversed().forEach { it.put(key, value) } }
    }

    /** From the bottom to the top. The other way round, a reader carries the old one upstairs again. */
    suspend fun invalidate(key: K) = fastToSlow.asReversed().forEach { it.remove(key) }
}
