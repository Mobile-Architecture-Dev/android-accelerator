package com.androidaccelerator.p22.ch01

import java.util.PriorityQueue

/** 10. Heap: the most played tracks. The heap is small, so this is O(n log k), not O(n log n) */
fun topTracks(plays: List<String>, k: Int): List<String> {
    val counts = plays.groupingBy { it }.eachCount()
    val worstFirst = compareBy<Map.Entry<String, Int>> { it.value }.thenByDescending { it.key }
    val best = PriorityQueue(worstFirst)
    for (entry in counts) {
        best += entry
        if (best.size > k) best.poll() // 👈 the worst of the best goes
    }
    return generateSequence { best.poll()?.key }.toList().asReversed()
}

/** Least recently used, built by hand: a map finds the node, and a ring knows the order. All O(1) */
class Lru<K, V>(private val capacity: Int) {
    private class Node<K, V>(val key: K?, var value: V?) {
        lateinit var before: Node<K, V>
        lateinit var after: Node<K, V>
    }

    private val map = HashMap<K, Node<K, V>>()
    private val end = Node<K, V>(null, null).apply { before = this; after = this }

    fun get(key: K): V? {
        val node = map[key] ?: return null
        unlink(node)
        linkFirst(node)
        return node.value
    }

    fun put(key: K, value: V) {
        map.remove(key)?.let(::unlink)
        linkFirst(Node(key, value).also { map[key] = it })
        if (map.size > capacity) end.before.let { unlink(it); map.remove(it.key) }
    }

    private fun unlink(n: Node<K, V>) { n.before.after = n.after; n.after.before = n.before }
    private fun linkFirst(n: Node<K, V>) { n.before = end; n.after = end.after; end.after.before = n; end.after = n }
}

/** The five-line version. Say that you know it, and ask which one they want to see */
class ShortLru<K, V>(private val capacity: Int) : LinkedHashMap<K, V>(16, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?) = size > capacity
}

class Comment(val id: Int, val text: String, val replies: List<Comment> = emptyList())
data class Row(val id: Int, val depth: Int)

/** A tree becomes a flat list for the LazyColumn. Collapsed comments keep their row, but hide their replies */
fun rows(comments: List<Comment>, collapsed: Set<Int> = emptySet()): List<Row> {
    val result = mutableListOf<Row>()
    val stack = ArrayDeque(comments.asReversed().map { it to 0 })
    while (stack.isNotEmpty()) {
        val (comment, depth) = stack.removeLast()
        result += Row(comment.id, depth)
        if (comment.id in collapsed) continue
        comment.replies.asReversed().forEach { stack.addLast(it to depth + 1) }
    }
    return result
}

/** At most [limit] calls in any [windowMillis]. The queue holds only calls that still count */
class WindowLimiter(private val limit: Int, private val windowMillis: Long) {
    private val calls = ArrayDeque<Long>()

    fun tryCall(now: Long): Boolean {
        while (calls.isNotEmpty() && calls.first() <= now - windowMillis) calls.removeFirst()
        if (calls.size == limit) return false
        calls.addLast(now)
        return true
    }
}

/** Debounce on paper: an event counts if nothing follows it within [quiet]. */
fun debounced(times: List<Long>, quiet: Long): List<Long> =
    times.filterIndexed { i, t -> i == times.lastIndex || times[i + 1] - t >= quiet }

/** Throttle on paper: the first one counts, and then there's a break. */
fun throttled(times: List<Long>, pause: Long): List<Long> {
    val result = mutableListOf<Long>()
    for (t in times) if (result.isEmpty() || t - result.last() >= pause) result += t
    return result
}
