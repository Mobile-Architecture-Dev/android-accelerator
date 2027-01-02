package com.androidaccelerator.p22.ch03

import java.util.TreeMap

data class Event(val title: String, val start: Long, val end: Long) { // the end doesn't belong to it
    init { require(start < end) }
}

/** No two events at the same time. Only the two neighbors have to be checked. O(log n) */
class Room {
    private val byStart = TreeMap<Long, Event>()

    fun book(event: Event): Boolean {
        val before = byStart.floorEntry(event.start)?.value
        val after = byStart.ceilingEntry(event.start)?.value
        if (before != null && before.end > event.start) return false
        if (after != null && after.start < event.end) return false
        byStart[event.start] = event
        return true
    }

    fun between(from: Long, until: Long): List<Event> {
        val first = byStart.floorKey(from)?.takeIf { byStart.getValue(it).end > from } ?: from
        return byStart.subMap(first, until).values.toList()
    }
}
