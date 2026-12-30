package com.androidaccelerator.p10.ch05

import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class RealtimeTest {
    private val server = MockWebServer()
    @AfterTest fun close() = server.close()

    @Test fun `the limit doubles, the jitter spreads`() {
        assertTrue((0..100).all { backoff(3) <= 8.seconds }); assertTrue((0..100).all { backoff(30) <= 60.seconds })
        val crowd = List(1000) { backoff(5, random = Random(it)).inWholeSeconds }.groupingBy { it }.eachCount()
        assertTrue(crowd.size >= 30, "$crowd"); assertTrue(crowd.values.max() < 80)
    }

    @Test fun `messages until the collector leaves`() = runBlocking {
        val closed = CompletableFuture<Boolean>()
        server.enqueue(MockResponse.Builder().webSocketUpgrade(object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) { repeat(5) { webSocket.send("m$it") } }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) { closed.complete(true) }
        }).build()); server.start()
        assertEquals(listOf("m0", "m1", "m2"), OkHttpClient().messages(Request(server.url("/chat"))).take(3).toList())
        assertTrue(closed.get(5, TimeUnit.SECONDS))
    }

    @Test fun `server events with an id, and where we stopped`() = runBlocking {
        server.enqueue(MockResponse.Builder().setHeader("Content-Type", "text/event-stream").body("id: 41\ndata: 1-0\n\nid: 42\ndata: 2-0\n\n").build()); server.start()
        val events = OkHttpClient().serverEvents(Request(server.url("/score")), lastId = "40").toList()
        assertEquals(listOf(ServerEvent("41", "1-0"), ServerEvent("42", "2-0")), events); assertEquals("40", server.takeRequest().headers["Last-Event-ID"])
    }

    @Test fun `order, doubles, gaps`() {
        val inbox = Inbox(); fun m(n: Long) = Numbered(n, "m$n")
        assertEquals(listOf(m(1)), inbox.receive(m(1))); assertEquals(emptyList(), inbox.receive(m(1)))
        assertEquals(emptyList(), inbox.receive(m(3))); assertEquals(1, inbox.gapAfter())
        assertEquals(listOf(m(2), m(3)), inbox.receive(m(2))); assertNull(inbox.gapAfter())
    }

    @Test fun `a thousand prices, a few pictures, and the last one is right`() = runTest {
        val ticks = flow { repeat(1000) { emit(Tick("ABC", it.toLong())); delay(2.milliseconds) } }
        val boards = ticks.asBoard(every = 250.milliseconds).toList()
        assertTrue(boards.size in 8..11, "${boards.size}"); assertEquals(999, boards.last()["ABC"])
    }
}
