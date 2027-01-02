package com.androidaccelerator.p21.ch03

enum class Load { NOTHING, PICTURE, FIRST_SECONDS }

data class Conditions(val metered: Boolean, val dataSaver: Boolean, val itemsPerSecond: Double)

/** What to prepare for the post that is [distance] posts below the screen. */
fun prefetch(distance: Int, isVideo: Boolean, now: Conditions): Load = when {
    now.dataSaver || now.itemsPerSecond > 6 -> Load.NOTHING
    isVideo && distance == 1 && !now.metered -> Load.FIRST_SECONDS
    distance <= (if (now.metered) 3 else 8) -> Load.PICTURE
    else -> Load.NOTHING
}
