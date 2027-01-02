package com.androidaccelerator.p22.ch06.gauntlet.pr10

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Pr10Test {
    @Test fun `a new post pushes an old one onto the next page`() = runTest {
        val server = ArrayDeque(listOf("c", "b", "a").map(::Post))
        val feed = Feed { page -> server.drop(page * 2).take(2) }
        feed.more(); server.addFirst(Post("d")); feed.more()
        assertEquals(listOf("c", "b", "a"), feed.posts.map { it.id })
    }

    @Test fun `a failed page isn't skipped`() = runTest {
        var online = false
        val feed = Feed { page -> if (online) listOf(Post("$page")) else throw IOException() }
        runCatching { feed.more() }; online = true; feed.more()
        assertEquals(listOf("0"), feed.posts.map { it.id })
    }
}
