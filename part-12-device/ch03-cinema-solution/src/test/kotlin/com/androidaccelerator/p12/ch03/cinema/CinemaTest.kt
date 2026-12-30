package com.androidaccelerator.p12.ch03.cinema

import kotlin.test.Test
import kotlin.test.assertEquals

class CinemaTest {
    private val log = mutableListOf<String>()
    private var built = 0
    private var scrapped = 0
    private val running = mutableSetOf<Int>()

    private inner class Fake(val number: Int) : Projector {
        var video = ""
        override fun load(video: String) { this.video = video; log += "load $video" }
        override fun play() { log += "play $video"; running += number }
        override fun pause() { log += "pause $video"; running -= number }
        override fun release() { scrapped++; running -= number }
    }

    private val cinema = Cinema(List(20) { "v$it" }) { Fake(++built) }

    private fun during(block: () -> Unit): List<String> { log.clear(); block(); return log.toList() }

    @Test fun `1 - the first film plays, the second one is ready`() =
        assertEquals(listOf("load v0", "play v0", "load v1"), during { cinema.onSettled(0) })

    @Test fun `2 - the next film starts without loading`() {
        cinema.onSettled(0)
        assertEquals(listOf("pause v0", "play v1", "load v2"), during { cinema.onSettled(1) })
    }

    @Test fun `3 - and so does the one before`() {
        cinema.onSettled(0); cinema.onSettled(1)
        assertEquals(listOf("pause v1", "play v0"), during { cinema.onSettled(0) })
    }

    @Test fun `4 - three projectors are enough for twenty films`() {
        (0..19).forEach { cinema.onSettled(it) }
        assertEquals(3, built)
        assertEquals(1, running.size)
    }

    @Test fun `5 - films that fly by are not loaded`() {
        cinema.onSettled(0)
        val calls = during { cinema.onScrollStarted(); cinema.onSettled(12) }
        assertEquals(listOf("pause v0", "load v12", "play v12", "load v13", "load v11"), calls)
        assertEquals(3, built)
    }

    @Test fun `6 - when memory is short, only the running film stays`() {
        cinema.onSettled(5)
        cinema.onLowMemory()
        assertEquals(2, scrapped)
        assertEquals(1, running.size)
        assertEquals(listOf("pause v5", "load v6", "play v6", "load v7"), during { cinema.onSettled(6) })
    }

    @Test fun `7 - settling twice on the same page changes nothing`() {
        cinema.onSettled(3)
        assertEquals(emptyList(), during { cinema.onSettled(3) })
    }

    @Test fun `8 - closing gives everything back`() {
        cinema.onSettled(0); cinema.onSettled(1); cinema.onSettled(9)
        cinema.close()
        assertEquals(built, scrapped)
        assertEquals(emptySet(), running)
    }
}
