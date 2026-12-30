package com.androidaccelerator.p10.ch04.refresh

import java.io.IOException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class RefreshTest {
    private class MemoryStore(tokens: Tokens?) : TokenStore {
        private val value = AtomicReference(tokens)
        override fun read(): Tokens? = value.get()
        override fun write(tokens: Tokens?) = value.set(tokens)
    }

    /** Rotates like a real one: each refresh token works exactly once. */
    private inner class Auth : AuthServer {
        val asked = AtomicInteger()
        var answer: (() -> Tokens)? = null
        override suspend fun refresh(refreshToken: String): Tokens {
            val n = asked.incrementAndGet(); delay(100); answer?.let { return it() }
            if (refreshToken != validRefresh) throw SessionExpired()
            validRefresh = "r$n"; validAccess = "a$n"; return Tokens("a$n", "r$n")
        }
    }

    @Volatile private var validAccess = "a-server"
    @Volatile private var validRefresh = "r0"
    private val api = MockWebServer()
    private val store = MemoryStore(Tokens("a0", "r0"))
    private val auth = Auth()
    private val ended = AtomicInteger()
    private val session = Session(store, auth) { ended.incrementAndGet() }
    private val client by lazy {
        OkHttpClient.Builder().addInterceptor(TokenInterceptor(api.hostName, session)).authenticator(TokenAuthenticator(session))
            .dns { listOf(java.net.InetAddress.getLoopbackAddress()) }.callTimeout(5, TimeUnit.SECONDS).build().apply { dispatcher.maxRequestsPerHost = 50 }
    }

    @BeforeTest fun open() {
        api.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest) =
                if (request.headers["Authorization"] == "Bearer $validAccess") MockResponse(body = "ok") else MockResponse(code = 401)
        }
        api.start()
    }
    @AfterTest fun close() = api.close()

    private fun send(host: String = api.hostName): CompletableFuture<String> {
        val future = CompletableFuture<String>()
        client.newCall(Request(api.url("/orders").newBuilder().host(host).build())).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) { future.complete("no connection") }
            override fun onResponse(call: Call, response: Response) { future.complete(response.use { it.code.toString() }) }
        })
        return future
    }

    @Test fun `1 a valid token isn't renewed`() { validAccess = "a0"; assertEquals("200", send().get()); assertEquals(0, auth.asked.get()) }

    @Test fun `2 after a 401, a new token and a second try`() {
        assertEquals("200", send().get()); assertEquals(1, auth.asked.get()); assertEquals(Tokens("a1", "r1"), store.read())
    }

    @Test fun `3 fifty at once, one refresh`() {
        assertEquals(List(50) { "200" }, List(50) { send() }.map { it.get() }); assertEquals(1, auth.asked.get()); assertEquals(0, ended.get())
    }

    @Test fun `4 a latecomer takes the token that's there`() = runBlocking {
        session.tokenAfter("a0"); assertEquals("a1", session.tokenAfter("a0")); assertEquals(1, auth.asked.get())
    }

    @Test fun `5 the session is over, once, for all fifty`() {
        validRefresh = "stolen and used"
        assertEquals(List(50) { "401" }, List(50) { send() }.map { it.get() })
        assertEquals(1, auth.asked.get()); assertEquals(1, ended.get()); assertNull(store.read())
    }

    @Test fun `6 a tunnel isn't a logout`() {
        auth.answer = { throw IOException("tunnel") }
        assertEquals("no connection", send().get()); assertEquals(0, ended.get()); assertEquals(Tokens("a0", "r0"), store.read())
    }

    @Test fun `7 it doesn't try for ever`() {
        auth.answer = { Tokens("still-wrong-${auth.asked.get()}", "r") }
        assertEquals("401", send().get()); assertEquals(1, auth.asked.get()); assertEquals(2, api.requestCount)
    }

    @Test fun `8 the token goes to nobody else`() { send(host = "images.test").get(); assertNull(api.takeRequest().headers["Authorization"]); assertEquals(0, auth.asked.get()) }

    @Test fun `9 whoever leaves the screen doesn't take the new token with them`() = runBlocking {
        val impatient = launch { session.tokenAfter("a0") }; delay(50); impatient.cancel(); impatient.join()
        assertEquals("a1", session.tokenAfter("a0")); assertEquals(1, auth.asked.get()); assertEquals(0, ended.get())
    }
}
