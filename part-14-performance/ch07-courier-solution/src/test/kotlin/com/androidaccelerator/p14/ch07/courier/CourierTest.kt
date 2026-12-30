package com.androidaccelerator.p14.ch07.courier

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

class CourierTest {
    private val radio = Radio()
    private val courier: Courier = ThriftyCourier(radio)
    private fun parcel(name: String, at: Long, waits: Long = 600_000, bytes: Int = 500) = Parcel(name, bytes, at, at + waits)
    private fun names() = radio.trips.map { (at, all) -> at to all.map { it.name } }

    @Test fun `one trip for sixty parcels`() {
        repeat(60) { courier.add(parcel("tap $it", at = it * 10_000L)) }
        courier.tick(courier.nextWakeUp()!!)
        assertEquals(1, radio.trips.size)
        assertEquals(10_000, radio.awakeMs) // instead of 600,000
    }

    @Test fun `never later than promised`() {
        courier.add(parcel("slow", at = 0, waits = 600_000))
        courier.add(parcel("urgent", at = 1_000, waits = 5_000))
        assertEquals(6_000, courier.nextWakeUp())
        courier.tick(5_999); assertEquals(0, radio.trips.size)
        courier.tick(6_000); assertEquals(listOf(6_000L to listOf("urgent", "slow")), names())
    }

    @Test fun `somebody else is driving anyway`() {
        courier.add(parcel("statistics", at = 0))
        radio.send(50_000, emptyList()) // the user opens a page
        courier.tick(50_300)
        assertEquals(listOf(50_300L to listOf("statistics")), names())
        assertEquals(10_300, radio.awakeMs) // 300 ms more, instead of 10 seconds
    }

    @Test fun `a full bag leaves at once`() {
        repeat(4) { courier.add(parcel("photo $it", at = it * 1_000L, bytes = 30_000)) }
        assertEquals(listOf(3_000L to List(4) { "photo $it" }), names())
    }

    @Test fun `an empty bag stays at home`() {
        assertNull(courier.nextWakeUp())
        courier.tick(1_000_000)
        assertEquals(0L, radio.awakeMs)
    }

    @Test fun `nothing gets lost, and nobody storms the door`() {
        courier.add(parcel("a", at = 0, waits = 1_000))
        courier.tick(1_000)
        courier.failed(1_000, radio.trips.last().second)
        courier.tick(1_500); assertEquals(1, radio.trips.size)
        assertEquals(31_000, courier.nextWakeUp())
        courier.tick(31_000); assertEquals(listOf("a"), radio.trips.last().second.map { it.name })
        assertEquals(2, radio.trips.size)
    }

    @Test fun `after a failure, the old ones still come first`() {
        courier.add(parcel("a", at = 0, waits = 1_000)); courier.tick(1_000)
        courier.add(parcel("b", at = 2_000, waits = 100_000))
        courier.failed(3_000, radio.trips.last().second)
        courier.tick(200_000)
        assertEquals(listOf("a", "b"), radio.trips.last().second.map { it.name })
    }
}
