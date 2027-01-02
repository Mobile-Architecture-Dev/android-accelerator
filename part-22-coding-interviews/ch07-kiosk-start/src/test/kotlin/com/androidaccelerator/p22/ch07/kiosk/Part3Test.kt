package com.androidaccelerator.p22.ch07.kiosk

import com.androidaccelerator.p22.ch07.kiosk.Event.Returned
import com.androidaccelerator.p22.ch07.kiosk.Event.Taken
import kotlin.test.Test
import kotlin.test.assertEquals

class Part3Test {
    private fun cents(minutes: Int) =
        Kiosk(members = setOf("ana")).bill(listOf(Taken("p1", "ana", 0), Returned("p1", minutes), Taken("p1", "ben", minutes), Returned("p1", 2 * minutes)), 100_000)

    @Test fun `the first half hour is free for members only`() {
        assertEquals(mapOf("ana" to 0, "ben" to 100), cents(30))
        assertEquals(mapOf("ana" to 100, "ben" to 200), cents(31))
    }

    @Test fun `the cap stays the same, and only the first half hour of a rental is free`() {
        assertEquals(600, cents(210)["ana"])
        assertEquals(700, cents(1441)["ana"])
    }
}
