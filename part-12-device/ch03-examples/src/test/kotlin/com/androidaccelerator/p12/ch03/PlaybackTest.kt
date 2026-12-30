package com.androidaccelerator.p12.ch03

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackTest {
    private val low = Quality(500_000, 360)
    private val middle = Quality(2_000_000, 720)
    private val high = Quality(5_000_000, 1080)
    private val chooser = QualityChooser(listOf(low, middle, high))

    @Test fun `spends only 70 percent of what it measured`() {
        assertEquals(low, QualityChooser(listOf(low, middle, high)).choose(2_500_000, 0))
        assertEquals(middle, QualityChooser(listOf(low, middle, high)).choose(3_000_000, 0))
    }

    @Test fun `goes up only with ten seconds in the buffer`() {
        chooser.choose(1_000_000, 0)
        assertEquals(low, chooser.choose(9_000_000, 9_000))
        assertEquals(high, chooser.choose(9_000_000, 10_000))
    }

    @Test fun `does not panic while the buffer is full`() {
        chooser.choose(9_000_000, 0)
        assertEquals(high, chooser.choose(1_000_000, 30_000))
        assertEquals(low, chooser.choose(1_000_000, 24_000))
    }

    @Test fun `the page itself comes first`() = assertEquals(listOf(4, 3, 5), neighbors(4, 9, 1))
}
