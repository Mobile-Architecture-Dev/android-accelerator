package com.androidaccelerator.p22.ch07.kiosk

import com.androidaccelerator.p22.ch07.kiosk.Event.Returned
import com.androidaccelerator.p22.ch07.kiosk.Event.Taken
import kotlin.test.Test
import kotlin.test.assertEquals

class Part2Test {
    private fun cents(minutes: Int) = Kiosk().bill(listOf(Taken("p1", "ana", 0), Returned("p1", minutes)), 100_000)["ana"]

    @Test fun `never more than 600 a day`() = assertEquals(listOf<Int?>(600, 600, 600), listOf(180, 181, 1440).map(::cents))

    @Test fun `the second day starts from zero`() = assertEquals(listOf<Int?>(700, 1200, 1300), listOf(1441, 2880, 2881).map(::cents))
}
