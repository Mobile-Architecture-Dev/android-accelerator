package com.androidaccelerator.p01.ch06.s4_generations

import java.lang.management.ManagementFactory

data class Point(val x: Int, val y: Int)

/** Millions of objects, and each one is dead a moment later. */
fun shortLived(count: Int): Long {
    var sum = 0L
    repeat(count) { sum += listOf(Point(it, it + 1)).sumOf { p -> p.x + p.y } }
    return sum
}

/** Every object stays in use, so the collector has to keep and copy all of them. */
fun longLived(count: Int): List<Point> = List(count) { Point(it, it + 1) }

private fun report(title: String, block: () -> Any) {
    val collectors = ManagementFactory.getGarbageCollectorMXBeans()
    val before = collectors.map { it.collectionCount to it.collectionTime }
    val kept = block()
    val lines = collectors.zip(before) { gc, (count, time) ->
        "${gc.name}: ${gc.collectionCount - count} runs, ${gc.collectionTime - time} ms"
    }
    println("$title\n  ${lines.joinToString("\n  ")}")
    check(kept !== Unit)
}

fun main() {
    report("50 million short-lived objects") { shortLived(50_000_000) }
    report("4 million objects that stay") { longLived(4_000_000) }
}
