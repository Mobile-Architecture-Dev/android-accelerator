package com.androidaccelerator.p10.ch01

import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

class NetworkingTest {
    private val server = MockWebServer()
    @AfterTest fun close() = server.close()

    private fun OkHttpClient.get(path: String = "/") = newCall(Request(server.url(path))).execute().use { it.body.string() to it }

    @Test fun `fresh means no request, stale means a question`() {
        val client = cachingClient(Files.createTempDirectory("http").toFile())
        server.enqueue(MockResponse.Builder().body("menu v1").setHeader("Cache-Control", "max-age=1").setHeader("ETag", "\"v1\"").build())
        server.enqueue(MockResponse.Builder().code(304).build())
        server.start()

        assertEquals("menu v1", client.get().first)
        val (_, second) = client.get()
        assertNull(second.networkResponse)         // from the cache, the radio slept
        assertEquals(1, server.requestCount)

        Thread.sleep(2_100)
        val (body, third) = client.get()
        assertEquals("menu v1", body)              // 304 has no body. This one's from the cache
        assertEquals(304, third.networkResponse!!.code)
        assertEquals(200, third.code)              // 👈 your code never sees the 304
        server.takeRequest()
        assertEquals("\"v1\"", server.takeRequest().headers["If-None-Match"])
    }

    @Test fun `without a Cache there is no caching`() {
        repeat(2) { server.enqueue(MockResponse.Builder().body("menu").setHeader("Cache-Control", "max-age=600").build()) }
        server.start()
        val client = OkHttpClient()
        repeat(2) { client.get() }
        assertEquals(2, server.requestCount)
    }

    @Test fun `a POST throws the cached GET away`() {
        val client = cachingClient(Files.createTempDirectory("http").toFile())
        repeat(3) { server.enqueue(MockResponse.Builder().body("menu $it").setHeader("Cache-Control", "max-age=600").build()) }
        server.start()
        assertEquals("menu 0", client.get().first)
        client.newCall(Request(server.url("/"), method = "POST", body = "soup".toRequestBody())).execute().close()
        assertEquals("menu 2", client.get().first)
    }

    private fun connectionsFor(protocol: Protocol): Int {
        val together = CountDownLatch(5)
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                together.countDown(); together.await(3, TimeUnit.SECONDS) // all five are here at the same time
                return MockResponse(body = "ok")
            }
        }
        if (protocol == Protocol.H2_PRIOR_KNOWLEDGE) server.protocols = listOf(protocol)
        server.start()
        val client = OkHttpClient.Builder().apply { if (protocol == Protocol.H2_PRIOR_KNOWLEDGE) protocols(listOf(protocol)) }.build()
        val done = CountDownLatch(5)
        repeat(5) {
            client.newCall(Request(server.url("/$it"))).enqueue(object : Callback {
                override fun onFailure(call: Call, e: java.io.IOException) = done.countDown()
                override fun onResponse(call: Call, response: Response) { response.close(); done.countDown() }
            })
        }
        assertTrue(done.await(10, TimeUnit.SECONDS))
        return client.connectionPool.connectionCount()
    }

    @Test fun `five requests over HTTP 1 need five connections`() = assertEquals(5, connectionsFor(Protocol.HTTP_1_1))
    @Test fun `five requests over HTTP 2 share one`() = assertEquals(1, connectionsFor(Protocol.H2_PRIOR_KNOWLEDGE))
}
