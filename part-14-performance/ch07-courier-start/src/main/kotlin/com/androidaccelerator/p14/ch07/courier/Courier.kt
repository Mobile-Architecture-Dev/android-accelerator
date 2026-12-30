package com.androidaccelerator.p14.ch07.courier

/** Something for the server. It may wait until [deadlineMs], and not longer. */
data class Parcel(val name: String, val bytes: Int, val createdMs: Long, val deadlineMs: Long)

/** The antenna: after a transfer, it stays awake for [TAIL_MS] in case something else comes. */
class Radio {
    val trips = mutableListOf<Pair<Long, List<Parcel>>>()
    var awakeMs = 0L; private set
    private var awakeUntil = Long.MIN_VALUE

    fun isAwake(nowMs: Long) = nowMs < awakeUntil

    fun send(nowMs: Long, parcels: List<Parcel>) {
        val until = nowMs + TAIL_MS
        awakeMs += until - maxOf(nowMs, awakeUntil)
        awakeUntil = until
        if (parcels.isNotEmpty()) trips += nowMs to parcels
    }

    companion object { const val TAIL_MS = 10_000L }
}

interface Courier {
    fun add(parcel: Parcel)

    /** When does the courier want to be woken up? Null: nothing to do. */
    fun nextWakeUp(): Long?

    /** Called every now and then: by the alarm, or because somebody else is using the radio anyway. */
    fun tick(nowMs: Long)

    /** The trip failed. Nothing may get lost, and don't try again at once. */
    fun failed(nowMs: Long, parcels: List<Parcel>)
}
