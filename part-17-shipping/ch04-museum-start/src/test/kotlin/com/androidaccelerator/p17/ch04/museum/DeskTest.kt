package com.androidaccelerator.p17.ch04.museum

import kotlin.test.Test
import kotlin.test.assertEquals

class DeskTest {
    private val desk: Desk = MyDesk()
    private val shipped = Order("A1", 1250, "EUR", 2, Status.SHIPPED, listOf("p1", "p2"))
    private val partly = shipped.copy(status = Status.PARTLY_SHIPPED)
    private fun ask(version: Int?, order: Order = shipped) = desk.answer(order, Client(version))

    @Test fun `1 today's app sees everything`() =
        assertEquals("A1: 1250 EUR, PARTLY_SHIPPED, 2 parcels", Museum.App50.show(ask(50, partly).body))

    @Test fun `2 the app from 2025 still works`() =
        assertEquals("A1: 1250 EUR, SHIPPED", Museum.App40.show(ask(40).body))

    @Test fun `3 a new status doesn't kill it`() =
        assertEquals("A1: 1250 EUR, PLACED", Museum.App40.show(ask(45, partly).body))

    @Test fun `4 the app from 2024 gets its old format, and nothing else`() =
        assertEquals("A1: 12.5, SHIPPED", Museum.App30.show(ask(30).body))

    @Test fun `5 yen have no cents`() =
        assertEquals("A1: 1250.0, SHIPPED", Museum.App30.show(ask(35, shipped.copy(currency = "JPY", decimals = 0)).body))

    @Test fun `6 it's warned that the end is near, and the others aren't`() {
        assertEquals(SUNSET, ask(39).headers["Sunset"])
        assertEquals(null, ask(40).headers["Sunset"])
    }

    @Test fun `7 an app that's too old gets a clear answer, and no broken data`() = assertEquals(426, ask(29).code)

    @Test fun `8 without a version, we assume the oldest one`() =
        assertEquals("A1: 12.5, PLACED", Museum.App30.show(ask(null, partly).body))

    @Test fun `9 an app from the future is welcome`() =
        assertEquals("A1: 1250 EUR, SHIPPED, 2 parcels", Museum.App50.show(ask(99).body))
}
