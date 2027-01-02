package com.androidaccelerator.p21.ch03

import kotlin.test.Test
import kotlin.test.assertEquals

class FeedTest {
    private val calm = Conditions(metered = false, dataSaver = false, itemsPerSecond = 1.0)

    @Test fun `near means more, and metered means less`() {
        assertEquals(Load.FIRST_SECONDS, prefetch(1, isVideo = true, calm))
        assertEquals(Load.PICTURE, prefetch(1, isVideo = true, calm.copy(metered = true)))
        assertEquals(Load.PICTURE, prefetch(8, isVideo = false, calm))
        assertEquals(Load.NOTHING, prefetch(4, isVideo = false, calm.copy(metered = true)))
    }

    @Test fun `nobody looks at anything during a fling`() =
        assertEquals(Load.NOTHING, prefetch(1, isVideo = false, calm.copy(itemsPerSecond = 12.0)))

    @Test fun `seen means one second, half visible, once`() {
        val reports = mutableListOf<String>()
        val tracker = SeenTracker(reports::add)
        tracker.onFrame(mapOf("a" to 0.9, "b" to 0.3), 0)
        tracker.onFrame(mapOf("a" to 0.9, "b" to 0.6), 900)
        assertEquals(emptyList(), reports)
        tracker.onFrame(mapOf("a" to 0.5, "b" to 0.9), 1_000)
        tracker.onFrame(mapOf("b" to 0.1), 1_800)
        tracker.onFrame(mapOf("a" to 0.9, "b" to 0.9), 2_000)
        tracker.onFrame(mapOf("a" to 0.9), 9_000)
        assertEquals(listOf("a"), reports)
    }
}
