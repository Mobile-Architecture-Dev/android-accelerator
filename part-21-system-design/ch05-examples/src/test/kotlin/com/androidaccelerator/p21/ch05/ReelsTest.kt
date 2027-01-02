package com.androidaccelerator.p21.ch05

import kotlin.test.Test
import kotlin.test.assertEquals

class ReelsTest {
    private val calm = Swiping(videosPerMinute = 6.0, metered = false, bufferedSeconds = 20)
    private fun plan(now: Swiping) = (1..6).map { stageFor(it, now) }

    @Test fun `the nearer, the more`() = assertEquals(
        listOf(Stage.PLAYER_READY, Stage.IN_MEMORY, Stage.ON_DISK, Stage.ON_DISK, Stage.ON_DISK, Stage.NOTHING),
        plan(calm),
    )

    @Test fun `the running video comes first`() =
        assertEquals(List(6) { Stage.NOTHING }, plan(calm.copy(bufferedSeconds = 2)))

    @Test fun `a fast swiper only gets the beginning of the next one`() =
        assertEquals(listOf(Stage.ON_DISK) + List(5) { Stage.NOTHING }, plan(calm.copy(videosPerMinute = 60.0)))

    @Test fun `three players are enough for a hundred videos`() {
        val pool = PlayerPool(3)
        assertEquals(setOf(1, 2, 3), (1..100).map { pool.playerFor(it) }.toSet())
    }

    @Test fun `going back one video keeps its player`() {
        val pool = PlayerPool(3)
        val players = (1..4).associateWith { pool.playerFor(it) }
        assertEquals(players[3], pool.playerFor(3))
    }
}
