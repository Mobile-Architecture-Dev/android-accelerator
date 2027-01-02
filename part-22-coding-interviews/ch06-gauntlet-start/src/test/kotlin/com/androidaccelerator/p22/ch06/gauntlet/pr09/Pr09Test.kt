package com.androidaccelerator.p22.ch06.gauntlet.pr09

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr09Test {
    @Test fun `prices have two digits`() = assertEquals(listOf("9.00", "17.99", "0.99"), listOf("10.00", "19.99", "1.10").map(::tenPercentOff))
}
