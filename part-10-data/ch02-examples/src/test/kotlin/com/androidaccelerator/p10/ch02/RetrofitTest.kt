package com.androidaccelerator.p10.ch02

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.lang.reflect.Proxy
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import retrofit2.HttpException

class RetrofitTest {
    private val server = MockWebServer()
    @AfterTest fun close() = server.close()
    private val client = OkHttpClient()
    private val api by lazy { server.start(); plantApi(server.url("/"), client) }

    @Test fun `the object is a Proxy`() = assertTrue(Proxy.isProxyClass(api.javaClass))

    @Test fun `body or exception`() = runBlocking {
        server.enqueue(MockResponse(body = """{"id":"1","name":"Fern","new":true}""")); server.enqueue(MockResponse(code = 404))
        assertEquals("Fern", api.plant("a/b").name)
        assertEquals("/plants/a%2Fb", server.takeRequest().target)
        assertEquals(404, assertFailsWith<HttpException> { api.plant("2") }.code())
    }

    @Test fun `Response never throws for a 404`() = runBlocking {
        server.enqueue(MockResponse(code = 404)); val r = api.plants(light = null)
        assertFalse(r.isSuccessful); assertEquals("/plants", server.takeRequest().target) // null → no query parameter
    }

    @Test fun `cancelling the coroutine cancels the call`() = runBlocking {
        server.enqueue(MockResponse.Builder().headersDelay(5, java.util.concurrent.TimeUnit.SECONDS).body("{}").build())
        val job = async { api.plant("1") }; delay(300); assertEquals(1, client.dispatcher.runningCallsCount())
        val start = System.nanoTime(); job.cancelAndJoin(); delay(200)
        assertEquals(0, client.dispatcher.runningCallsCount()); assertTrue(System.nanoTime() - start < 2_000_000_000)
    }

    @Test fun `Ktor with an engine that isn't there`() = runBlocking {
        val engine = MockEngine { request ->
            if (request.url.encodedPath.endsWith("1")) respond("""{"id":"1","name":"Fern"}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
            else respond("", HttpStatusCode.NotFound)
        }
        val api = KtorPlantApi(engine, "https://example.com")
        assertEquals("Fern", api.plant("1").name); assertFailsWith<ClientRequestException> { api.plant("2") }; Unit
    }
}
