package com.androidaccelerator.p22.ch07.kiosk

import com.androidaccelerator.p22.ch07.kiosk.Event.Returned
import com.androidaccelerator.p22.ch07.kiosk.Event.Taken
import kotlin.test.Test
import kotlin.test.assertEquals

class Part4Test {
    private val week = 7 * 24 * 60

    @Test fun `exactly a week is still a rental`() =
        assertEquals(4200, Kiosk().bill(listOf(Taken("p1", "ana", 0), Returned("p1", week)), week)["ana"])

    @Test fun `after that, it's yours`() =
        assertEquals(3000, Kiosk().bill(listOf(Taken("p1", "ana", 0), Returned("p1", week + 1)), week + 1)["ana"])

    @Test fun `also if it never came back`() {
        val events = listOf(Taken("p1", "ana", 0))
        assertEquals(emptyMap(), Kiosk().bill(events, week))
        assertEquals(mapOf("ana" to 3000), Kiosk().bill(events, week + 1))
    }
}
