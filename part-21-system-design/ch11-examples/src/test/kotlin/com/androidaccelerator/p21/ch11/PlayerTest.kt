package com.androidaccelerator.p21.ch11

import kotlin.test.Test
import kotlin.test.assertEquals

class PlayerTest {
    @Test fun `who starts again means it`() {
        val tv = Progress("f", session = 1, seconds = 5_000, watchedAt = 100)
        val phone = Progress("f", session = 2, seconds = 120, watchedAt = 200)
        assertEquals(phone, merge(tv, phone))
        assertEquals(phone, merge(phone, tv))
    }

    @Test fun `within one session, the later moment counts, even after rewinding`() {
        val before = Progress("f", 1, seconds = 900, watchedAt = 100)
        val rewound = Progress("f", 1, seconds = 600, watchedAt = 130)
        assertEquals(rewound, merge(before, rewound))
    }

    @Test fun `credits mean finished`() {
        val film = Film(seconds = 3_000, creditsFrom = 2_850)
        assertEquals(
            listOf(Shelf.NOTHING, Shelf.CONTINUE, Shelf.NEXT_EPISODE),
            listOf(20, 1_500, 2_900).map { shelfFor(Progress("f", 1, it, 0), film) },
        )
    }

    @Test fun `the license is renewed before the flight, and not on the plane`() {
        val film = Saved("f", 800, rightsUntil = 100, finishedAt = null, lastPlayed = 0)
        assertEquals(Playable.YES, playable(film, now = 50, online = true, renewBeforeMillis = 20))
        assertEquals(Playable.RENEW_ONLINE, playable(film, now = 90, online = true, renewBeforeMillis = 20))
        assertEquals(Playable.YES, playable(film, now = 90, online = false, renewBeforeMillis = 20))
        assertEquals(Playable.EXPIRED, playable(film, now = 100, online = false, renewBeforeMillis = 20))
    }

    @Test fun `first what's expired, then what's been watched, and never the rest`() {
        val films = listOf(
            Saved("new", 900, 1_000, finishedAt = null, lastPlayed = 1),
            Saved("seen", 700, 1_000, finishedAt = 40, lastPlayed = 40),
            Saved("expired", 500, 10, finishedAt = null, lastPlayed = 2),
        )
        assertEquals(listOf("expired"), suggestToDelete(films, now = 50, neededMegabytes = 400))
        assertEquals(listOf("expired", "seen"), suggestToDelete(films, now = 50, neededMegabytes = 5_000))
    }
}
