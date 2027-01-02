package com.androidaccelerator.p21.ch05

enum class Stage { NOTHING, ON_DISK, IN_MEMORY, PLAYER_READY }

data class Swiping(val videosPerMinute: Double, val metered: Boolean, val bufferedSeconds: Int)

/** [distance]: 1 is the next video, -1 is the previous one. */
fun stageFor(distance: Int, now: Swiping): Stage = when {
    now.bufferedSeconds < 5 -> Stage.NOTHING
    now.videosPerMinute > 40 -> if (distance == 1) Stage.ON_DISK else Stage.NOTHING
    distance == 1 -> Stage.PLAYER_READY
    distance == -1 -> Stage.IN_MEMORY
    distance == 2 -> Stage.IN_MEMORY
    distance in 3..5 && !now.metered -> Stage.ON_DISK
    else -> Stage.NOTHING
}

/** Two players take turns. A third one is only needed for going back quickly. */
class PlayerPool(size: Int) {
    private val players = ArrayDeque((1..size).toList())
    private val inUse = linkedMapOf<Int, Int>()

    /** Returns the number of the player for this video. Takes away the one that's furthest from it. */
    fun playerFor(video: Int): Int = inUse.getOrPut(video) {
        players.removeFirstOrNull() ?: run {
            val furthest = inUse.keys.maxBy { kotlin.math.abs(it - video) }
            inUse.remove(furthest)!!
        }
    }
}
