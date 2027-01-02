package com.androidaccelerator.p22.ch06.gauntlet.pr13

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr13Test {
    private val now = Instant.parse("2027-01-02T20:00:00Z")

    @Test fun `in India, it's already tomorrow`() =
        assertEquals(false, isToday(Instant.parse("2027-01-02T10:00:00Z"), now, ZoneId.of("Asia/Kolkata")))

    @Test fun `in London, it isn't`() =
        assertEquals(true, isToday(Instant.parse("2027-01-02T10:00:00Z"), now, ZoneId.of("Europe/London")))
}
