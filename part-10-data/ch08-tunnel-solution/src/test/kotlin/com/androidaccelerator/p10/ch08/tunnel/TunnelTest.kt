package com.androidaccelerator.p10.ch08.tunnel

import java.io.IOException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield

@OptIn(ExperimentalCoroutinesApi::class)
class TunnelTest {
    /** Two posts per page. The token is a position in the list of changes. */
    private class FakeServer : Server {
        val posts = linkedMapOf<String, Post>(); val changes = mutableListOf<String>(); val answers = mutableMapOf<String, Post>(); val received = mutableListOf<String>()
        var online = true; var loseAnswers = 0; var expired: String? = null; var refuse = false; var pauseBefore: CompletableDeferred<Unit>? = null
        fun put(post: Post) { posts[post.id] = post; changes += post.id }
        fun delete(id: String) { posts -= id; changes += id }
        override suspend fun setLike(key: String, postId: String, liked: Boolean): Post {
            yield(); if (!online) throw IOException("tunnel"); received += key; pauseBefore?.await()
            if (refuse) throw Rejected("post is locked")
            val answer = answers.getOrPut(key) { posts.getValue(postId).let { it.copy(likedByMe = liked, likes = it.likes + if (liked) 1 else -1) }.also(::put) } // it only adds: a double would show
            if (loseAnswers > 0) { loseAnswers--; throw IOException("timeout") }
            return answer
        }
        override suspend fun changesSince(token: String?): Changes {
            yield(); if (!online) throw IOException("tunnel")
            val from = token?.toInt() ?: 0; if (token != null && token == expired) throw TokenExpired()
            val ids = changes.drop(from).take(2); val next = from + ids.size
            return Changes(ids.mapNotNull { posts[it] }, ids.filter { it !in posts }, "$next", next < changes.size)
        }
    }

    private val server = FakeServer(); private val disk = MutableStateFlow(Saved()); private val rejected = mutableListOf<String>(); private var keys = 0
    private fun engine() = SyncEngine(disk, server, { "k${++keys}" }, { rejected += it.postId })
    private val engine = engine()
    private suspend fun shown(id: String = "a") = engine.posts.first().firstOrNull { it.id == id }?.let { it.likedByMe to it.likes }
    @BeforeTest fun three() { for (id in listOf("a", "b", "c")) server.put(Post(id, "Post $id", 10, false)) }

    @Test fun `1 everything arrives, page by page`() = runTest { assertTrue(engine.sync()); assertEquals(listOf("a", "b", "c"), engine.posts.first().map { it.id }); assertEquals("3", disk.value.token) }

    @Test fun `2 a like in the tunnel is visible at once`() = runTest {
        engine.sync(); server.online = false; engine.setLike("a", true); assertEquals(true to 11, shown())
        assertFalse(engine.sync()); assertEquals(true to 11, shown()); assertEquals(1, disk.value.outbox.size)
        server.online = true; assertTrue(engine.sync()); assertEquals(true to 11, shown()); assertEquals(11, server.posts["a"]!!.likes); assertEquals(emptyList(), disk.value.outbox)
    }

    @Test fun `3 the answer got lost, and it still counts once`() = runTest {
        engine.sync(); engine.setLike("a", true); server.loseAnswers = 1; assertFalse(engine.sync()); assertTrue(engine.sync())
        assertEquals(11, server.posts["a"]!!.likes); assertEquals(listOf("k1", "k1"), server.received)
    }

    @Test fun `4 a new process goes on with the old wishes`() = runTest { engine.sync(); engine.setLike("a", true); val key = disk.value.outbox.single().key; engine().sync(); assertEquals(listOf(key), server.received) }

    @Test fun `5 on, off, on, off, and nobody has to know`() = runTest {
        engine.sync(); server.online = false; repeat(3) { engine.setLike("a", true); engine.setLike("a", false) }; engine.setLike("b", true); server.online = true; engine.sync()
        assertEquals(1, server.received.size); assertEquals(false to 10, shown()); assertEquals(true to 11, shown("b"))
    }

    @Test fun `6 a change of mind while it's on its way`() = runTest {
        engine.sync(); engine.setLike("a", true); val pause = CompletableDeferred<Unit>(); server.pauseBefore = pause
        val job = launch { engine.sync() }; runCurrent(); engine.setLike("a", false); assertEquals(false to 10, shown()); pause.complete(Unit); job.join()
        assertEquals(2, server.received.size); assertEquals(false to 10, shown()); assertEquals(10, server.posts["a"]!!.likes)
    }

    @Test fun `7 the server says no, and the others aren't held up`() = runTest {
        engine.sync(); engine.setLike("a", true); server.refuse = true; assertTrue(engine.sync()); assertEquals(false to 10, shown()); assertEquals(listOf("a"), rejected); assertEquals(emptyList(), disk.value.outbox)
    }

    @Test fun `8 deleted elsewhere is deleted here`() = runTest { engine.sync(); server.delete("b"); engine.sync(); assertEquals(listOf("a", "c"), engine.posts.first().map { it.id }) }

    @Test fun `9 only what's new, and my wish stays on top`() = runTest {
        engine.sync(); server.refuse = false; server.online = false; engine.setLike("a", true); server.online = true; server.put(server.posts["a"]!!.copy(likes = 50))
        server.loseAnswers = 1; engine.sync(); assertEquals(true to 11, shown()); engine.sync(); assertEquals(true to 51, shown())
    }

    @Test fun `10 away for a year`() = runTest {
        engine.sync(); server.delete("b"); server.put(Post("d", "Post d", 0, false)); server.expired = "3"; engine.setLike("a", true)
        val sizes = mutableListOf<Int>(); backgroundScope.launch { engine.posts.collect { sizes += it.size } }; runCurrent()
        assertTrue(engine.sync()); runCurrent(); assertEquals(setOf("a", "c", "d"), engine.posts.first().map { it.id }.toSet()); assertEquals(true to 11, shown()); assertTrue(sizes.min() >= 3, "$sizes")
    }

    @Test fun `11 five calls at once`() = runTest { engine.sync(); engine.setLike("a", true); List(5) { async { engine.sync() } }.awaitAll(); assertEquals(listOf("k1"), server.received) }
}
