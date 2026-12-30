package com.androidaccelerator.p10.ch07.lru

/** Keeps what was used last. Both functions take the same time with 10 and with 10 million entries. */
class LruCache<K : Any, V : Any>(
    private val maxSize: Long,
    private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 },
    private val onRemoved: (K, V) -> Unit = { _, _ -> },
    private val sizeOf: (K, V) -> Long = { _, _ -> 1 },
) {
    private class Node<K, V>(val key: K?, var value: V?, val size: Long, val endsAt: Long) {
        lateinit var before: Node<K, V>
        lateinit var after: Node<K, V>
    }

    private val lock = Any()
    private val map = HashMap<K, Node<K, V>>()
    private val end = Node<K, V>(null, null, 0, 0).apply { before = this; after = this } // 👈 a ring: no null checks
    private var total = 0L

    init { require(maxSize > 0) }

    val size: Long get() = synchronized(lock) { total }

    fun get(key: K): V? {
        val gone: Node<K, V>
        synchronized(lock) {
            val node = map[key] ?: return null
            if (nowMillis() < node.endsAt) { node.unlink(); node.linkFirst(); return node.value }
            drop(node); gone = node
        }
        onRemoved(key, gone.value!!)
        return null
    }

    fun put(key: K, value: V, ttlMillis: Long = Long.MAX_VALUE) {
        val size = sizeOf(key, value)
        require(size >= 0)
        val now = nowMillis()
        val endsAt = if (ttlMillis > Long.MAX_VALUE - now) Long.MAX_VALUE else now + ttlMillis
        val removed = mutableListOf<Node<K, V>>()
        synchronized(lock) {
            map[key]?.let { drop(it); removed += it }
            if (size <= maxSize) {
                Node(key, value, size, endsAt).also { map[key] = it; it.linkFirst(); total += size }
                while (total > maxSize) end.before.let { drop(it); removed += it }
            }
        }
        removed.forEach { onRemoved(it.key!!, it.value!!) } // 👈 outside of the lock: foreign code
    }

    private fun drop(node: Node<K, V>) { map.remove(node.key); node.unlink(); total -= node.size }
    private fun Node<K, V>.unlink() { before.after = after; after.before = before }
    private fun Node<K, V>.linkFirst() { before = end; after = end.after; end.after.before = this; end.after = this }
}
