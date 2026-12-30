package com.androidaccelerator.p10.ch02

import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import mockwebserver3.SocketEffect
import okhttp3.Cache
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

class OkHttpTest {
    private val server = MockWebServer()
    @AfterTest fun close() = server.close()

    @Test fun `who sees what during a redirect`() {
        server.enqueue(MockResponse.Builder().code(302).setHeader("Location", "/new").build())
        server.enqueue(MockResponse(body = "here")); server.start()
        val app = mutableListOf<String>(); val net = mutableListOf<String>()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain -> chain.proceed(chain.request()).also { app += "${it.code}" } }
            .addNetworkInterceptor { chain -> chain.proceed(chain.request()).also { net += "${it.code}, gzip asked: ${chain.request().header("Accept-Encoding")}" } }
            .build()
        client.newCall(Request(server.url("/old"))).execute().close()
        assertEquals(listOf("200"), app)
        assertEquals(listOf("302, gzip asked: gzip", "200, gzip asked: gzip"), net)
    }

    @Test fun `a network interceptor sleeps when the cache answers`() {
        server.enqueue(MockResponse.Builder().body("x").setHeader("Cache-Control", "max-age=60").build()); server.start()
        var app = 0; var net = 0
        val client = OkHttpClient.Builder().cache(Cache(kotlin.io.path.createTempDirectory().toFile(), 1_000_000))
            .addInterceptor { app++; it.proceed(it.request()) }.addNetworkInterceptor { net++; it.proceed(it.request()) }.build()
        repeat(2) { client.newCall(Request(server.url("/"))).execute().use { r -> r.body.string() } }
        assertEquals(2 to 1, app to net)
    }

    @Test fun `five per host, the sixth one waits`() {
        val inside = AtomicInteger(); val most = AtomicInteger()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                most.accumulateAndGet(inside.incrementAndGet(), ::maxOf); Thread.sleep(150); inside.decrementAndGet()
                return MockResponse(body = "ok")
            }
        }
        server.start()
        val client = OkHttpClient(); val done = CountDownLatch(12)
        repeat(12) {
            client.newCall(Request(server.url("/$it"))).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) = done.countDown()
                override fun onResponse(call: Call, response: Response) { response.close(); done.countDown() }
            })
        }
        assertEquals(7, client.dispatcher.queuedCallsCount())
        done.await(10, TimeUnit.SECONDS); assertEquals(5, most.get())
    }

    @Test fun `execute doesn't stand in that queue`() {
        val inside = AtomicInteger(); val most = AtomicInteger()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                most.accumulateAndGet(inside.incrementAndGet(), ::maxOf); Thread.sleep(300); inside.decrementAndGet()
                return MockResponse(body = "ok")
            }
        }
        server.start(); val client = OkHttpClient()
        List(8) { thread { client.newCall(Request(server.url("/$it"))).execute().close() } }.forEach { it.join() }
        assertEquals(8, most.get())
    }

    @Test fun `an unclosed body keeps its connection`() {
        repeat(3) { server.enqueue(MockResponse(body = "x".repeat(200_000))) }; server.start()
        val client = OkHttpClient()
        repeat(3) { client.newCall(Request(server.url("/"))).execute() } // ❌ nobody closes them
        assertEquals(3, client.connectionPool.connectionCount()); assertEquals(0, client.connectionPool.idleConnectionCount())
    }

    /** The connection was lying in the pool, and the server closes it when the next request arrives. */
    private fun postOverAReusedConnection(retry: Boolean): Int {
        server.enqueue(MockResponse(body = "warm"))
        server.enqueue(MockResponse.Builder().onResponseStart(SocketEffect.CloseSocket()).build()) // it has *read* the POST
        server.enqueue(MockResponse(body = "paid")); server.start()
        val client = OkHttpClient.Builder().retryOnConnectionFailure(retry).build()
        client.newCall(Request(server.url("/"))).execute().use { it.body.string() }
        try { client.newCall(Request(server.url("/pay"), method = "POST", body = "7 coins".toRequestBody())).execute().close() } catch (e: IOException) { }
        return server.requestCount - 1
    }

    @Test fun `OkHttp may send a POST twice`() = assertEquals(2, postOverAReusedConnection(retry = true))
    @Test fun `unless you forbid it`() = assertEquals(1, postOverAReusedConnection(retry = false))

    @Test fun `a 500 isn't an exception for OkHttp`() {
        server.enqueue(MockResponse(code = 500)); server.start()
        OkHttpClient().newCall(Request(server.url("/"))).execute().use { assertEquals(500, it.code); assertNull(it.cacheResponse) }
        server.close(); assertFailsWith<IOException> { OkHttpClient().newCall(Request(server.url("/"))).execute() }
    }
}
