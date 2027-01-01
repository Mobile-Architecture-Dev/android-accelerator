package com.androidaccelerator.p18.ch05

/** One app somewhere out there that uses our SDK. */
typealias Setup = Map<String, String>

/** Every combination. Correct, and never finished. */
fun everything(axes: Map<String, List<String>>): List<Setup> =
    axes.entries.fold(listOf(emptyMap())) { all, (axis, values) -> all.flatMap { setup -> values.map { setup + (axis to it) } } }

/**
 * The corners, where things break: everything old, everything new, and each axis alone at its other end.
 * The values have to be sorted from old to new.
 */
fun corners(axes: Map<String, List<String>>): List<Setup> {
    val oldest = axes.mapValues { it.value.first() }
    val newest = axes.mapValues { it.value.last() }
    return (listOf(oldest, newest) + axes.keys.flatMap { listOf(newest + (it to oldest.getValue(it)), oldest + (it to newest.getValue(it))) }).distinct()
}
