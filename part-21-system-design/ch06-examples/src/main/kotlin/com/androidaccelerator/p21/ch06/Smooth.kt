package com.androidaccelerator.p21.ch06

data class Fix(val lat: Double, val lon: Double, val bearing: Double, val atMillis: Long)

/** The marker lives a little in the past. So it always knows where it's going next. */
class SmoothMarker(private val delayMillis: Long = 2_000) {
    private val fixes = ArrayDeque<Fix>()

    fun add(fix: Fix) {
        if (fixes.isNotEmpty() && fix.atMillis <= fixes.last().atMillis) return
        fixes += fix
        if (fixes.size > 20) fixes.removeFirst()
    }

    fun at(nowMillis: Long): Fix? {
        val time = nowMillis - delayMillis
        val next = fixes.firstOrNull { it.atMillis > time } ?: return fixes.lastOrNull()
        val last = fixes.lastOrNull { it.atMillis <= time } ?: return next
        val share = (time - last.atMillis).toDouble() / (next.atMillis - last.atMillis)
        return Fix(
            lat = last.lat + (next.lat - last.lat) * share,
            lon = last.lon + (next.lon - last.lon) * share,
            bearing = turn(last.bearing, next.bearing, share),
            atMillis = time,
        )
    }
}

/** From 350 to 10 degrees, it's 20 to the right, and not 340 to the left. */
fun turn(from: Double, to: Double, share: Double): Double {
    val shortWay = (to - from + 540) % 360 - 180
    return (from + shortWay * share + 360) % 360
}
