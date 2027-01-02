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
    private val holder = arrayOfNulls<String>(parent.size)

    fun lock(room: Int, user: String): Boolean {
        if (holder[room] != null) return false // TODO above? below?
        holder[room] = user
        return true
    }

    fun unlock(room: Int, user: String): Boolean {
        holder[room] = null // TODO whose lock was it?
        return true
    }

    fun upgrade(room: Int, user: String): Boolean = false // TODO
}
