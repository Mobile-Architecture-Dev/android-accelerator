package com.androidaccelerator.p10.ch08

/** Last write wins. Short, popular, and it throws one of the two away. */
data class Stamped<T>(val value: T, val at: Long)
fun <T> lastWriteWins(a: Stamped<T>, b: Stamped<T>): Stamped<T> = if (b.at > a.at) b else a

data class Memo(val title: String, val body: String, val color: String)
data class Merged(val memo: Memo, val conflicts: List<String>)

/** Field by field, with the version that both started from. */
fun merge(base: Memo, mine: Memo, theirs: Memo): Merged {
    val conflicts = mutableListOf<String>()
    fun pick(name: String, field: (Memo) -> String): String {
        val (b, m, t) = Triple(field(base), field(mine), field(theirs))
        return when {
            m == t || t == b -> m         // the same, or only I have changed it
            m == b -> t                   // only they have
            else -> { conflicts += name; t } // 👈 both. Now it's a question for the product, not for the code
        }
    }
    return Merged(Memo(pick("title") { it.title }, pick("body") { it.body }, pick("color") { it.color }), conflicts)
}

enum class Order { BEFORE, AFTER, SAME, CONCURRENT }

/** One counter per device. It can say "neither knew about the other". A clock on the wall can't. */
data class VectorClock(val counts: Map<String, Int> = emptyMap()) {
    fun tick(device: String) = VectorClock(counts + (device to (counts[device] ?: 0) + 1))
    fun merge(other: VectorClock) = VectorClock((counts.keys + other.counts.keys).associateWith { maxOf(counts[it] ?: 0, other.counts[it] ?: 0) })
    fun compare(other: VectorClock): Order {
        val keys = counts.keys + other.counts.keys
        val less = keys.any { (counts[it] ?: 0) < (other.counts[it] ?: 0) }
        val more = keys.any { (counts[it] ?: 0) > (other.counts[it] ?: 0) }
        return when { less && more -> Order.CONCURRENT; less -> Order.BEFORE; more -> Order.AFTER; else -> Order.SAME }
    }
}

/** A set that can be merged in any order, as often as you like (an "OR-Set"). */
data class SharedSet<T>(private val added: Map<String, T> = emptyMap(), private val removed: Set<String> = emptySet()) {
    val items: Set<T> get() = added.filterKeys { it !in removed }.values.toSet()
    fun add(item: T, uniqueTag: String) = copy(added = added + (uniqueTag to item))
    fun remove(item: T) = copy(removed = removed + added.filterValues { it == item }.keys) // 👈 only the adds I've seen
    fun merge(other: SharedSet<T>) = SharedSet(added + other.added, removed + other.removed)
}
