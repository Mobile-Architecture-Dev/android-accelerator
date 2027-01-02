package com.androidaccelerator.p22.ch03.parking

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class Part1Test {
    private val lot = ParkingLot(listOf(Spot("s", SpotSize.SMALL), Spot("m", SpotSize.MEDIUM), Spot("l", SpotSize.LARGE))) { false }

    @Test fun `everybody gets a spot that's big enough`() {
        assertEquals("l", lot.enter(Vehicle.VAN, 0)?.spot?.id)
        assertEquals("m", lot.enter(Vehicle.CAR, 0)?.spot?.id)
        assertNull(lot.enter(Vehicle.CAR, 0))
        assertEquals("s", lot.enter(Vehicle.MOTORCYCLE, 0)?.spot?.id)
    }

    @Test fun `whoever leaves makes room`() {
        val ticket = assertNotNull(lot.enter(Vehicle.VAN, 0))
        assertNull(lot.enter(Vehicle.VAN, 1))
        lot.leave(ticket, 2)
        assertNotNull(lot.enter(Vehicle.VAN, 3))
    }

    @Test fun `each started hour counts`() {
        fun price(vehicle: Vehicle, minutes: Long) = lot.leave(assertNotNull(lot.enter(vehicle, 0)), minutes)
        assertEquals(listOf(200L, 200L, 400L), listOf(1L, 60L, 61L).map { price(Vehicle.CAR, it) })
        assertEquals(100, price(Vehicle.MOTORCYCLE, 30)); assertEquals(300, price(Vehicle.VAN, 30))
    }

    @Test fun `nobody leaves twice`() {
        val ticket = assertNotNull(lot.enter(Vehicle.CAR, 0))
        lot.leave(ticket, 1)
        assertFailsWith<IllegalStateException> { lot.leave(ticket, 2) }
    }
}
