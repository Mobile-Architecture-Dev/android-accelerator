package com.androidaccelerator.p09.ch07.graph

/** TODO 1: the modules of the first circle, or null. Two ways to the same module aren't a circle. */
fun findCycle(graph: Graph): List<String>? = null

/** TODO 2: [changed] itself, and everyone who has to be tested again. */
fun affectedBy(graph: Graph, changed: String): Set<String> = setOf(changed)

/** TODO 3: the direct neighbors, and whatever they pass on with `api`. */
fun visibleFrom(graph: Graph, module: String): Set<String> = graph.modules.getValue(module).map { it.to }.toSet()

/** TODO 4: "product -> cart-impl", for everyone except the app. */
fun forbidden(graph: Graph): List<String> = emptyList()

/** TODO 5: how long does it take with as many machines as you like? */
fun buildSeconds(graph: Graph, seconds: Map<String, Int>): Int = seconds.values.sum()
