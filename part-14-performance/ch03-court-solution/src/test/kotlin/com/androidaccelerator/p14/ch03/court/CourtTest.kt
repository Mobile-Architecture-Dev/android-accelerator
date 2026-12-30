package com.androidaccelerator.p14.ch03.court

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CourtTest {
    private val court: Court = FrameCourt()
    private fun frame(ui: Int, render: Int = 2, gpu: Int = 2, start: Int = 0, deadline: Int = 16, queued: Int = 0, late: Boolean = false) =
        Frame(start.toDouble(), ui.toDouble(), render.toDouble(), gpu.toDouble(), deadline.toDouble(), queued, late)

    @Test fun `all three have to be done before the deadline`() {
        assertEquals(-4.0, court.overrun(frame(ui = 8)))
        assertEquals(9.0, court.overrun(frame(ui = 10, render = 5, gpu = 10)))
    }

    @Test fun `120 Hz has another deadline`() {
        assertEquals(Guilty.NOBODY, court.judge(frame(ui = 8, deadline = 16)))
        assertEquals(Guilty.UI_THREAD, court.judge(frame(ui = 8, deadline = 8)))
    }

    @Test fun `each of the three can be the slowest`() {
        assertEquals(Guilty.UI_THREAD, court.judge(frame(ui = 25)))
        assertEquals(Guilty.RENDER_THREAD, court.judge(frame(ui = 3, render = 20)))
        assertEquals(Guilty.GPU, court.judge(frame(ui = 3, gpu = 20)))
    }

    @Test fun `an innocent frame that got the thread too late`() =
        assertEquals(Guilty.LATE_START, court.judge(frame(ui = 5, start = 30)))

    @Test fun `a small delay at the start is no excuse`() =
        assertEquals(Guilty.UI_THREAD, court.judge(frame(ui = 30, start = 1)))

    @Test fun `on time, but the queue in front was full`() =
        assertEquals(Guilty.FULL_QUEUE, court.judge(frame(ui = 5, queued = 2, late = true)))

    @Test fun `on time, and shown late anyway`() =
        assertEquals(Guilty.THE_SYSTEM, court.judge(frame(ui = 5, late = true)))

    @Test fun `the average would have been fine`() {
        val report = court.report(List(97) { frame(ui = 4) } + List(3) { frame(ui = 90) })
        assertEquals(Report(100, 3, -8.0, -8.0, 78.0, Guilty.UI_THREAD), report)
    }

    @Test fun `who's guilty most often`() {
        val report = court.report(List(5) { frame(ui = 3) } + List(3) { frame(ui = 3, gpu = 30) } + frame(ui = 30))
        assertEquals(Guilty.GPU, report.worst)
        assertEquals(4, report.janky)
    }
}
