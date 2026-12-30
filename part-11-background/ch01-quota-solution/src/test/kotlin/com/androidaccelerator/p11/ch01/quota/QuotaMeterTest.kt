package com.androidaccelerator.p11.ch01.quota

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class QuotaMeterTest {
    private val noon = 12.hours

    private fun meter(bucket: Bucket, vararg runs: Run) =
        QuotaMeter(bucket).apply { runs.forEach(::record) }

    @Test fun `a fresh app has the whole budget`() {
        assertEquals(20.minutes, meter(Bucket.ACTIVE).left(noon))
    }

    @Test fun `a run counts while it is inside the window`() {
        val meter = meter(Bucket.ACTIVE, Run(noon, noon + 20.minutes))
        assertEquals(Duration.ZERO, meter.left(noon + 30.minutes))
    }

    @Test fun `the budget does not reset on the hour, it comes back minute by minute`() {
        val meter = meter(Bucket.ACTIVE, Run(noon, noon + 20.minutes))
        assertEquals(0.minutes, meter.left(noon + 60.minutes))
        assertEquals(5.minutes, meter.left(noon + 65.minutes))
        assertEquals(20.minutes, meter.left(noon + 80.minutes))
    }

    @Test fun `a job starts now when it fits`() {
        val meter = meter(Bucket.ACTIVE, Run(noon, noon + 5.minutes))
        assertEquals(noon + 10.minutes, meter.nextStart(noon + 10.minutes, 15.minutes))
    }

    @Test fun `a job waits until enough old minutes left the window`() {
        val meter = meter(Bucket.ACTIVE, Run(noon, noon + 20.minutes))
        assertEquals(noon + 68.minutes, meter.nextStart(noon + 20.minutes, 8.minutes))
    }

    @Test fun `several old runs give their time back one after the other`() {
        val meter = meter(
            Bucket.ACTIVE,
            Run(noon, noon + 5.minutes),
            Run(noon + 30.minutes, noon + 45.minutes),
        )
        assertEquals(noon + 95.minutes, meter.nextStart(noon + 45.minutes, 10.minutes))
    }

    @Test fun `a job longer than the budget never fits in one piece`() {
        assertNull(meter(Bucket.RARE).nextStart(noon, 11.minutes))
    }

    @Test fun `the same history feels very different in a lower bucket`() {
        val meter = meter(Bucket.ACTIVE, Run(noon, noon + 10.minutes))
        assertEquals(noon + 11.minutes, meter.nextStart(noon + 11.minutes, 10.minutes))
        meter.moveTo(Bucket.RARE)
        assertEquals(noon + 24.hours + 10.minutes, meter.nextStart(noon + 11.minutes, 10.minutes))
    }
}
