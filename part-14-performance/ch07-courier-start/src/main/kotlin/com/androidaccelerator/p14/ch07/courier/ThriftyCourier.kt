package com.androidaccelerator.p14.ch07.courier

/** Rings the doorbell for every single parcel. */
class ThriftyCourier(
    private val radio: Radio,
    private val maxBytes: Int = 100_000,
    private val waitAfterFailureMs: Long = 30_000,
) : Courier {
    override fun add(parcel: Parcel) = radio.send(parcel.createdMs, listOf(parcel)) // TODO: does it have to be now?
    override fun nextWakeUp(): Long? = null
    override fun tick(nowMs: Long) = Unit
    override fun failed(nowMs: Long, parcels: List<Parcel>) = radio.send(nowMs, parcels)
}
