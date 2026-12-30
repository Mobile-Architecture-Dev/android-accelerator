package com.androidaccelerator.p14.ch07.courier

class ThriftyCourier(
    private val radio: Radio,
    private val maxBytes: Int = 100_000,
    private val waitAfterFailureMs: Long = 30_000,
) : Courier {
    private val waiting = ArrayDeque<Parcel>()
    private var failures = 0
    private var notBefore = Long.MIN_VALUE

    override fun add(parcel: Parcel) { waiting += parcel; if (waiting.sumOf { it.bytes } >= maxBytes) tick(parcel.createdMs) }

    override fun nextWakeUp(): Long? = waiting.minOfOrNull { it.deadlineMs }?.coerceAtLeast(notBefore)

    override fun tick(nowMs: Long) {
        if (waiting.isEmpty() || nowMs < notBefore) return
        val full = waiting.sumOf { it.bytes } >= maxBytes
        val urgent = waiting.any { it.deadlineMs <= nowMs }
        if (!full && !urgent && !radio.isAwake(nowMs)) return
        // If we're going anyway, everybody comes along.
        val trip = waiting.sortedBy { it.deadlineMs }
        waiting.clear()
        failures = 0
        radio.send(nowMs, trip)
    }

    override fun failed(nowMs: Long, parcels: List<Parcel>) {
        parcels.asReversed().filter { it !in waiting }.forEach(waiting::addFirst)
        notBefore = nowMs + waitAfterFailureMs * (1L shl failures.coerceAtMost(6))
        failures++
    }
}
