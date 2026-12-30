package com.androidaccelerator.p13.ch05

/** Which modules have to be tested after a change? The changed ones, and everything that's built on them. */
fun affected(changed: Set<String>, dependsOn: Map<String, Set<String>>): Set<String> {
    val result = changed.toMutableSet()
    var grew = true
    while (grew) {
        grew = result.addAll(dependsOn.filterValues { needs -> needs.any { it in result } }.keys)
    }
    return result
}
