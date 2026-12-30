package com.androidaccelerator.p12.ch01

import kotlin.math.hypot

/** Meters on a flat map. Good enough for a few kilometers. */
data class Point(val x: Double, val y: Double)

/** Where to draw the car between two positions. [fraction] goes from 0 to 1. */
fun between(from: Point, to: Point, fraction: Double): Point {
    val f = fraction.coerceIn(0.0, 1.0)
    return Point(from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f)
}

/** Turns the short way round: from 350° to 10° are 20 degrees, and not 340. */
fun turn(from: Double, to: Double, fraction: Double): Double {
    val shortest = ((to - from) % 360 + 540) % 360 - 180
    return (from + shortest * fraction.coerceIn(0.0, 1.0) + 360) % 360
}

/** The nearest point on the planned route, or null when the car really is somewhere else. */
fun snap(position: Point, route: List<Point>, maxMeters: Double): Point? =
    route.zipWithNext { a, b -> nearestOn(a, b, position) }
        .minByOrNull { hypot(it.x - position.x, it.y - position.y) }
        ?.takeIf { hypot(it.x - position.x, it.y - position.y) <= maxMeters }

private fun nearestOn(a: Point, b: Point, p: Point): Point {
    val length2 = (b.x - a.x) * (b.x - a.x) + (b.y - a.y) * (b.y - a.y)
    if (length2 == 0.0) return a
    return between(a, b, ((p.x - a.x) * (b.x - a.x) + (p.y - a.y) * (b.y - a.y)) / length2)
}
