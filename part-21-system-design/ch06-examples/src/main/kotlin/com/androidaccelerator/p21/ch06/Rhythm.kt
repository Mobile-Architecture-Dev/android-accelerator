package com.androidaccelerator.p21.ch06

enum class Watching { NOBODY, WAITING_FOR_PICKUP, ON_THE_TRIP }

/** How often the driver's phone measures, and how often it sends. The server decides, as it knows who's looking. */
data class Rhythm(val measureSeconds: Int, val sendSeconds: Int)

fun rhythmFor(watching: Watching, metersToPickup: Int): Rhythm = when (watching) {
    Watching.NOBODY -> Rhythm(measureSeconds = 30, sendSeconds = 60)
    Watching.WAITING_FOR_PICKUP -> if (metersToPickup < 500) Rhythm(1, 2) else Rhythm(4, 8)
    Watching.ON_THE_TRIP -> Rhythm(4, 12)
}
