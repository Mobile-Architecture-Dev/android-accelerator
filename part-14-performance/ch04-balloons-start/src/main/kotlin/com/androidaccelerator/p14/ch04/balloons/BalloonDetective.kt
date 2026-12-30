package com.androidaccelerator.p14.ch04.balloons

/** Finds some way, by accident, and doesn't know what it costs. */
class BalloonDetective : Detective {
    override fun pathTo(heap: Heap, id: Int): LeakPath? {
        val holder = heap.objects.values.firstOrNull { o -> o.refs.any { it.to == id } } ?: return null
        return LeakPath(listOf(holder.type, holder.refs.first { it.to == id }.field)) // TODO: all the way from the root
    }

    override fun retainedBytes(heap: Heap, id: Int) = heap.objects.getValue(id).bytes // TODO: and what it holds?

    override fun report(heap: Heap, watched: List<Int>): List<Leak> =
        watched.mapNotNull { id -> pathTo(heap, id)?.let { Leak(it.steps.joinToString(" -> "), 1, retainedBytes(heap, id), it) } }
}
