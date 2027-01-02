package com.androidaccelerator.p21.ch08

/** The name of a letter. It never changes, whatever is written around it. */
data class LetterId(val clock: Int, val phone: String) : Comparable<LetterId> {
    override fun compareTo(other: LetterId) = compareValuesBy(this, other, { it.clock }, { it.phone })
}

sealed interface Op
data class Insert(val id: LetterId, val after: LetterId?, val letter: Char) : Op
data class Delete(val id: LetterId) : Op

/** A small text CRDT (RGA). Each phone has one. They only exchange [Op]s, in any order that respects cause and effect. */
class SharedText(private val phone: String) {
    private class Node(val insert: Insert, var deleted: Boolean = false)

    private val nodes = mutableListOf<Node>()
    private var clock = 0
    val text get() = nodes.filterNot { it.deleted }.joinToString("") { it.insert.letter.toString() }

    /** With the tombstones: this is what the memory really holds. */
    val stored get() = nodes.size

    fun type(position: Int, letter: Char): Op {
        val visible = nodes.filterNot { it.deleted }
        val after = visible.getOrNull(position - 1)?.insert?.id
        return Insert(LetterId(clock + 1, phone), after, letter).also(::apply)
    }

    fun erase(position: Int): Op =
        Delete(nodes.filterNot { it.deleted }[position].insert.id).also(::apply)

    fun apply(op: Op) {
        when (op) {
            is Delete -> nodes.first { it.insert.id == op.id }.deleted = true
            is Insert -> if (nodes.none { it.insert.id == op.id }) insert(op)
        }
    }

    private fun insert(op: Insert) {
        clock = maxOf(clock, op.id.clock)
        var index = if (op.after == null) 0 else nodes.indexOfFirst { it.insert.id == op.after } + 1
        while (index < nodes.size && nodes[index].insert.id > op.id) index++
        nodes.add(index, Node(op))
    }
}
