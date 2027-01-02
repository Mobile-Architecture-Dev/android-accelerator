package com.androidaccelerator.p22.ch02

import java.util.concurrent.atomic.AtomicInteger

/**
 * Lock tree without one big lock. Everybody first announces themselves, and then looks.
 * If two get in each other's way, it can happen that both withdraw. But never that both succeed.
 */
class AtomicLockTree(private val parent: IntArray) { // parent of the root: -1. Users are greater than 0
    private val holder = Array(parent.size) { AtomicInteger(0) } // 0: free, -7: user 7 is trying, 7: theirs
    private val busyBelow = Array(parent.size) { AtomicInteger(0) }

    fun lock(node: Int, user: Int): Boolean {
        if (!holder[node].compareAndSet(0, -user)) return false // 1. announce: here
        above(node) { busyBelow[it].incrementAndGet() }         // 2. announce: to everybody above
        var free = busyBelow[node].get() == 0                   // 3. and only now: look
        above(node) { if (holder[it].get() != 0) free = false }
        if (free) holder[node].set(user) else release(node)
        return free
    }

    fun unlock(node: Int, user: Int): Boolean {
        if (!holder[node].compareAndSet(user, -user)) return false
        release(node)
        return true
    }

    private fun release(node: Int) {
        holder[node].set(0)
        above(node) { busyBelow[it].decrementAndGet() }
    }

    private inline fun above(node: Int, action: (Int) -> Unit) {
        var n = parent[node]
        while (n >= 0) { action(n); n = parent[n] }
    }
}
