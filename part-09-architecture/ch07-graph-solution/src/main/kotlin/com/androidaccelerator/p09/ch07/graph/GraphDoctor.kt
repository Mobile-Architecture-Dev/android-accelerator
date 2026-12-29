package com.androidaccelerator.p09.ch07.graph

/** Depth first. White: not seen yet. On the path: we're below it right now. Done: no circle from here on. */
fun findCycle(graph: Graph): List<String>? {
    val done = mutableSetOf<String>()
    val path = mutableListOf<String>()

    fun visit(module: String): List<String>? {
        if (module in done) return null
        val start = path.indexOf(module)
        if (start >= 0) return path.subList(start, path.size).toList() // 👈 without the way that led us here
        path += module
        for (edge in graph.modules[module].orEmpty()) visit(edge.to)?.let { return it }
        path.removeLast()
        done += module
        return null
    }
    return graph.modules.keys.firstNotNullOfOrNull(::visit)
}

/** Backwards through the graph: who needs [changed], and who needs those? */
fun affectedBy(graph: Graph, changed: String): Set<String> {
    val users = graph.modules.flatMap { (from, edges) -> edges.map { it.to to from } }.groupBy({ it.first }, { it.second })
    return reach(changed) { users[it].orEmpty() }
}

/** What can [module] use in its code? The direct neighbors, and whatever they pass on with `api`. */
fun visibleFrom(graph: Graph, module: String): Set<String> =
    graph.modules[module].orEmpty().flatMap { edge ->
        reach(edge.to) { next -> graph.modules[next].orEmpty().filter { it.api }.map { it.to } }
    }.toSet()

private fun reach(start: String, next: (String) -> List<String>): Set<String> {
    val seen = linkedSetOf(start)
    val todo = ArrayDeque(listOf(start))
    while (todo.isNotEmpty()) next(todo.removeFirst()).forEach { if (seen.add(it)) todo += it }
    return seen
}

fun forbidden(graph: Graph): List<String> = graph.modules.filterKeys { it != "app" }
    .flatMap { (from, edges) -> edges.filter { it.to.endsWith("-impl") }.map { "$from -> ${it.to}" } }

/** With as many machines as you like, the longest chain still takes its time. */
fun buildSeconds(graph: Graph, seconds: Map<String, Int>): Int {
    val finished = mutableMapOf<String, Int>()
    fun finish(module: String): Int = finished[module] ?: (
        seconds.getValue(module) + (graph.modules[module].orEmpty().maxOfOrNull { finish(it.to) } ?: 0)
    ).also { finished[module] = it }
    return graph.modules.keys.maxOf(::finish)
}
