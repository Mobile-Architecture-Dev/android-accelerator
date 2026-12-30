package com.androidaccelerator.p14.ch04.balloons

class BalloonDetective : Detective {
    override fun pathTo(heap: Heap, id: Int): LeakPath? {
        val cameFrom = HashMap<Int, Pair<Int, String>?>()
        val queue = ArrayDeque<Int>()
        for (root in heap.roots.keys) { cameFrom[root] = null; queue += root }
        while (queue.isNotEmpty()) {
            val now = queue.removeFirst()
            if (now == id) return LeakPath(walkBack(heap, now, cameFrom))
            for (ref in heap.objects.getValue(now).refs) {
                if (ref.weak || ref.to in cameFrom) continue
                cameFrom[ref.to] = now to ref.field
                queue += ref.to
            }
        }
        return null
    }

    private fun walkBack(heap: Heap, id: Int, cameFrom: Map<Int, Pair<Int, String>?>): List<String> {
        val steps = ArrayDeque<String>()
        var now = id
        while (true) {
            val (before, field) = cameFrom[now] ?: break
            steps.addFirst(field)
            now = before
        }
        steps.addFirst(heap.roots.getValue(now))
        return steps
    }

    /** Everything that can be reached now, minus everything that can still be reached without this object. */
    override fun retainedBytes(heap: Heap, id: Int): Int =
        (reachable(heap, without = null) - reachable(heap, without = id)).sumOf { heap.objects.getValue(it).bytes }

    private fun reachable(heap: Heap, without: Int?): Set<Int> {
        val seen = HashSet<Int>()
        val queue = ArrayDeque(heap.roots.keys)
        while (queue.isNotEmpty()) {
            val now = queue.removeFirst()
            if (now == without || !seen.add(now)) continue
            heap.objects.getValue(now).refs.filterNot { it.weak }.forEach { queue += it.to }
        }
        return seen
    }

    override fun report(heap: Heap, watched: List<Int>): List<Leak> = watched
        .mapNotNull { id -> pathTo(heap, id)?.let { id to it } }
        .groupBy { (id, path) -> signature(path) + " -> " + heap.objects.getValue(id).type }
        .map { (signature, all) -> Leak(signature, all.size, all.sumOf { retainedBytes(heap, it.first) }, all.first().second) }
        .sortedByDescending { it.retainedBytes }

    /** The position in a list is an accident. The bug is the list. */
    private fun signature(path: LeakPath) = path.steps.joinToString(" -> ") { it.replace(Regex("\\[\\d+]"), "[x]") }
}
