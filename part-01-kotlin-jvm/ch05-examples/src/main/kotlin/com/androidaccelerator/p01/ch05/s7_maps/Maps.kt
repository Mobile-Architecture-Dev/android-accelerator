package com.androidaccelerator.p01.ch05.s7_maps

import java.util.concurrent.ConcurrentHashMap

/** The same bucket for every key: what a bad hashCode() does. */
class BadKey(val id: Int) : Comparable<BadKey> {
    override fun hashCode() = 42
    override fun equals(other: Any?) = other is BadKey && other.id == id
    override fun compareTo(other: BadKey) = id.compareTo(other.id)
}

class TapCounter {
    private val taps = ConcurrentHashMap<String, Int>()

    fun buggyOnTap(button: String) {
        taps[button] = (taps[button] ?: 0) + 1          // ❌ two safe calls, one unsafe pair
    }

    fun onTap(button: String) {
        taps.merge(button, 1, Int::plus)                // ✅ one atomic step
    }

    fun count(button: String): Int = taps[button] ?: 0
}
