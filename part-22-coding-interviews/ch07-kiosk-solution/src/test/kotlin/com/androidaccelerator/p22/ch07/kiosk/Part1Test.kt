package com.androidaccelerator.p22.ch07.kiosk

import com.androidaccelerator.p22.ch07.kiosk.Event.Returned
import com.androidaccelerator.p22.ch07.kiosk.Event.Taken
import kotlin.test.Test
import kotlin.test.assertEquals

class Part1Test {
    private val kiosk = Kiosk()

    @Test fun `each started half hour`() {
        for ((minutes, cents) in mapOf(1 to 100, 30 to 100, 31 to 200, 95 to 400)) {
            assertEquals(mapOf("ana" to cents), kiosk.bill(listOf(Taken("p1", "ana", 0), Returned("p1", minutes)), 1000))
        }
    }

    @Test fun `several rentals, several users`() = assertEquals(
        mapOf("ana" to 300, "ben" to 100),
        kiosk.bill(listOf(Taken("p1", "ana", 0), Taken("p2", "ben", 5), Returned("p1", 30), Returned("p2", 20), Taken("p2", "ana", 40), Returned("p2", 90)), 1000),
    )

    @Test fun `what's still out isn't on the bill`() = assertEquals(emptyMap(), kiosk.bill(listOf(Taken("p1", "ana", 0)), 100))
}
