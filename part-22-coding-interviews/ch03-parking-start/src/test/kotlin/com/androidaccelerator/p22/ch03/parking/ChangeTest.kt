package com.androidaccelerator.p22.ch03.parking

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ChangeTest {
    private val spots = listOf(Spot("c", SpotSize.MEDIUM, charger = true), Spot("m", SpotSize.MEDIUM), Spot("l", SpotSize.LARGE))
    private val lot = ParkingLot(spots) { it >= 10_000 } // from minute 10,000 on, it's the weekend

    @Test fun `only electric cars get a charger`() {
        assertEquals("m", lot.enter(Vehicle.CAR, 0)?.spot?.id)
        assertEquals("l", lot.enter(Vehicle.CAR, 0)?.spot?.id)
        assertNull(lot.enter(Vehicle.CAR, 0))
        assertEquals("c", lot.enter(Vehicle.CAR, 0, electric = true)?.spot?.id)
    }

    @Test fun `without a free charger, an electric car takes a normal spot`() {
        assertEquals(listOf("c", "m", "l", null), List(4) { lot.enter(Vehicle.CAR, 0, electric = true)?.spot?.id })
    }

    @Test fun `charging costs extra, parking without charging doesn't`() {
        val charging = assertNotNull(lot.enter(Vehicle.CAR, 0, electric = true))
        val normal = assertNotNull(lot.enter(Vehicle.CAR, 0, electric = true))
        assertEquals(500, lot.leave(charging, 61)); assertEquals(400, lot.leave(normal, 61))
    }

    @Test fun `flat rate on weekends`() {
        val long = assertNotNull(lot.enter(Vehicle.VAN, 10_000))
        assertEquals(500, lot.leave(long, 12_000))
        val electric = assertNotNull(lot.enter(Vehicle.CAR, 10_000, electric = true))
        assertEquals(600, lot.leave(electric, 10_000 + 90))
    }

    @Test fun `what counts is when you came`() {
        val friday = assertNotNull(lot.enter(Vehicle.CAR, 9_990))
        assertEquals(200, lot.leave(friday, 10_020))
    }
}
