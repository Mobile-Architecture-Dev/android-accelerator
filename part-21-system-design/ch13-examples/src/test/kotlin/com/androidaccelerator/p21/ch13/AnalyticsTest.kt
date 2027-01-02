package com.androidaccelerator.p21.ch13

import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsTest {
    private val queue = Queue(events = 5, bytes = 2_000, oldestAgeMillis = 1_000, hasUrgent = false)
    private val now = Moment(online = true, metered = false, radioAwake = false, goingToBackground = false)

    @Test fun `every flush has a reason`() {
        assertEquals(null, flushReason(queue, now))
        assertEquals("full", flushReason(queue.copy(events = 50), now))
        assertEquals("old", flushReason(queue.copy(oldestAgeMillis = 30_000), now))
        assertEquals(null, flushReason(queue.copy(oldestAgeMillis = 30_000), now.copy(metered = true)))
        assertEquals("ride along", flushReason(queue.copy(events = 10), now.copy(radioAwake = true)))
        assertEquals("background", flushReason(queue, now.copy(goingToBackground = true)))
        assertEquals(null, flushReason(queue.copy(hasUrgent = true), now.copy(online = false)))
    }

    @Test fun `the server can slow us down, and switch us off`() {
        assertEquals(ServerSays.Later(300), read(429, 300))
        assertEquals(ServerSays.NeverAgain, read(410, null))
        assertEquals(ServerSays.TooLarge, read(413, null))
        assertEquals(ServerSays.Thanks, read(400, null))
    }
}
