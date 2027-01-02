package com.androidaccelerator.p22.ch02.locktree

/**
 * A tree of rooms. Whoever locks a room, locks everything inside it, too.
 *
 * - lock:    works if the room is free, and nobody has locked anything above or below it.
 * - unlock:  works only for the user who locked exactly this room.
 * - upgrade: turns several locks below into one lock here. Works if at least one room below is locked,
 *            all of them belong to this user, and neither this room nor one above it is locked.
 *
 * All functions may be called by several threads at the same time.
 */

class LockTree(private val parent: List<Int>) { // parent of the root: -1
    private val guard = Any()
    private val holder = arrayOfNulls<String>(parent.size)
    private val lockedBelow = Array(parent.size) { mutableSetOf<Int>() } // 👈 each room knows the locks below it

    /** O(height) */
    fun lock(room: Int, user: String): Boolean = synchronized(guard) {
        if (holder[room] != null || lockedBelow[room].isNotEmpty() || above(room).any { holder[it] != null }) return false
        set(room, user)
        true
    }

    /** O(height) */
    fun unlock(room: Int, user: String): Boolean = synchronized(guard) {
        if (holder[room] != user) return false
        clear(room)
        true
    }

    /** O(locks below * height). Checks everything first, and only then changes something. */
    fun upgrade(room: Int, user: String): Boolean = synchronized(guard) {
        val below = lockedBelow[room]
        if (holder[room] != null || below.isEmpty()) return false
        if (below.any { holder[it] != user } || above(room).any { holder[it] != null }) return false
        below.toList().forEach(::clear) // 👈 a copy, as clear() changes the set
        set(room, user)
        true
    }

    private fun above(room: Int) = generateSequence(parent[room]) { parent[it] }.takeWhile { it >= 0 }
    private fun set(room: Int, user: String) { holder[room] = user; above(room).forEach { lockedBelow[it] += room } }
    private fun clear(room: Int) { holder[room] = null; above(room).forEach { lockedBelow[it] -= room } }
}
