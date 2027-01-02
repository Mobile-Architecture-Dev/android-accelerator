package com.androidaccelerator.p21.ch02

import kotlin.test.Test
import kotlin.test.assertEquals

class BuildingBlocksTest {
    @Test fun `with an offset, two new posts push two old ones onto the next page`() {
        val server = PostServer(40)
        val first = server.byOffset(0, 20)
        repeat(2) { server.publish() }
        assertEquals(2, first.intersect(server.byOffset(20, 20).toSet()).size)
    }

    @Test fun `with a cursor, nothing is double and nothing is missing`() {
        val server = PostServer(40)
        val first = server.after(null, 20)
        repeat(2) { server.publish() }
        val second = server.after(first.next, 20)
        assertEquals((40L downTo 1L).toList(), (first.posts + second.posts).map { it.id })
        assertEquals(null, second.next)
    }

    @Test fun `each need gets the cheapest thing that works`() {
        assertEquals(Transport.PUSH, transportFor(News(screenVisible = false, bothWays = true, maxDelaySeconds = 1)))
        assertEquals(Transport.WEBSOCKET, transportFor(News(true, bothWays = true, maxDelaySeconds = 1)))
        assertEquals(Transport.SSE, transportFor(News(true, bothWays = false, maxDelaySeconds = 1)))
        assertEquals(Transport.POLLING, transportFor(News(true, bothWays = false, maxDelaySeconds = 60)))
        assertEquals(Worker.WORK_MANAGER, workerFor(Work(mustSurviveTheScreen = true)))
        assertEquals(Worker.TRANSFER_JOB, workerFor(Work(true, largeTransferTheUserStarted = true)))
        assertEquals(Worker.FOREGROUND_SERVICE, workerFor(Work(true, userWatchesAllTheTime = true)))
        assertEquals(Worker.COROUTINE, workerFor(Work(mustSurviveTheScreen = false)))
    }
}
