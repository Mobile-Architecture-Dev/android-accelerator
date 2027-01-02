package com.androidaccelerator.p21.ch06

import kotlin.test.Test
import kotlin.test.assertEquals

class TrackingTest {
    private fun fix(lat: Double, seconds: Long, bearing: Double = 0.0) = Fix(lat, 0.0, bearing, seconds * 1_000)

    @Test fun `between two positions, the car glides`() {
        val marker = SmoothMarker(delayMillis = 4_000)
        marker.add(fix(10.0, 0))
        marker.add(fix(11.0, 4))
        assertEquals(listOf(10.0, 10.25, 10.5, 11.0), listOf(4L, 5L, 6L, 9L).map { marker.at(it * 1_000)!!.lat })
    }

    @Test fun `an old position doesn't pull the car back`() {
        val marker = SmoothMarker(delayMillis = 0)
        marker.add(fix(10.0, 8))
        marker.add(fix(5.0, 2))
        assertEquals(10.0, marker.at(9_000)!!.lat)
    }

    @Test fun `it turns the short way`() {
        assertEquals(0.0, turn(350.0, 10.0, 0.5))
        assertEquals(355.0, turn(10.0, 340.0, 0.5))
    }

    @Test fun `nobody is watching, so nobody has to hurry`() {
        assertEquals(60, rhythmFor(Watching.NOBODY, 0).sendSeconds)
        assertEquals(2, rhythmFor(Watching.WAITING_FOR_PICKUP, 300).sendSeconds)
    }
}
