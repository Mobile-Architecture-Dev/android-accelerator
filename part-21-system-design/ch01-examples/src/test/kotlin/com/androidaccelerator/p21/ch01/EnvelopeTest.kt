package com.androidaccelerator.p21.ch01

import kotlin.test.Test
import kotlin.test.assertEquals

class EnvelopeTest {
    @Test fun `a feed costs 31 megabytes a day`() =
        assertEquals(30.6, FeedUse(6, 30, 150, 20).megabytesPerDay(), 0.01)

    @Test fun `one full-width photo takes nearly 6 megabytes in memory`() =
        assertEquals(5.83, bitmapMegabytes(1080, 1350), 0.01)

    @Test fun `polling every five seconds with a million people is 200,000 requests per second`() =
        assertEquals(200_000, requestsPerSecond(1_000_000, 5))
}
