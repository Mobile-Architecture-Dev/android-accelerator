package com.androidaccelerator.p21.ch17

data class Module(val name: String, val owner: String, val needs: Set<String> = emptySet())

/** Everything that has to be built and tested again if [changed] changes. */
fun affected(modules: List<Module>, changed: Set<String>): Set<String> {
    val usedBy = modules.flatMap { m -> m.needs.map { it to m.name } }.groupBy({ it.first }, { it.second })
    val result = changed.toMutableSet()
    val waiting = ArrayDeque(changed)
    while (waiting.isNotEmpty()) {
        for (user in usedBy[waiting.removeFirst()].orEmpty()) if (result.add(user)) waiting += user
    }
    return result
}

/** A feature may know contracts and the platform, and never the inside of another feature. */
fun forbidden(modules: List<Module>): List<String> = modules.flatMap { m ->
    m.needs.filter { it.startsWith("feature:") && it.endsWith(":impl") && m.name != "app" }.map { "${m.name} -> $it" }
}
