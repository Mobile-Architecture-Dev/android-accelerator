package com.androidaccelerator.p12.ch04

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrameBudgetTest {
    @Test fun `a fast analysis sees everything`() =
        assertEquals(FrameReport(analyzed = 300, dropped = 0, oldestMs = 0), keepOnlyLatest(300, everyMs = 33, analysisMs = 20))

    @Test fun `a slow analysis skips pictures, but never looks at old ones`() {
        val report = keepOnlyLatest(300, everyMs = 33, analysisMs = 100)
        println("FRAMES $report")
        assertTrue(report.analyzed in 95..105)
        assertTrue(report.oldestMs <= 33)
    }
}
