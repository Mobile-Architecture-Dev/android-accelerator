package com.androidaccelerator.p17.ch01

import kotlin.math.absoluteValue

/** One release on a track. [percent] is the size of the rollout. */
data class Release(val versionCode: Int, val percent: Double, val halted: Boolean = false)

/**
 * A small model of a track in the Play Console, as the help pages describe it.
 * It isn't Google's code. It's there to try out what "halt" does, and what it doesn't.
 */
class Track {
    private val releases = mutableListOf<Release>()

    fun rollOut(versionCode: Int, percent: Double) {
        require(releases.none { it.versionCode >= versionCode }) { "Version code $versionCode has already been used, or is too low" }
        releases += Release(versionCode, percent)
    }

    fun raise(versionCode: Int, percent: Double) = change(versionCode) {
        require(percent >= it.percent) { "A rollout can't get smaller" }
        it.copy(percent = percent)
    }

    fun halt(versionCode: Int) {
        check(releases.any { it.versionCode < versionCode && it.percent == 100.0 && !it.halted }) { "There's no earlier version to go back to" }
        change(versionCode) { it.copy(halted = true) }
    }

    fun resume(versionCode: Int) = change(versionCode) { it.copy(halted = false) }

    /** What the store offers to this person right now. */
    fun offers(user: String): Int? =
        releases.filter { !it.halted && bucket(user) < it.percent }.maxOfOrNull { it.versionCode }

    private fun change(versionCode: Int, how: (Release) -> Release) {
        val at = releases.indexOfFirst { it.versionCode == versionCode }
        releases[at] = how(releases[at])
    }

    private fun bucket(user: String) = (user.hashCode() * -1640531527 ushr 8).absoluteValue % 10_000 / 100.0
}

class Phone(val user: String, var installed: Int? = null) {
    /** Android only replaces an app by one with a higher version code. */
    fun visitStore(track: Track) {
        val offer = track.offers(user) ?: return
        if (offer > (installed ?: 0)) installed = offer
    }
}
