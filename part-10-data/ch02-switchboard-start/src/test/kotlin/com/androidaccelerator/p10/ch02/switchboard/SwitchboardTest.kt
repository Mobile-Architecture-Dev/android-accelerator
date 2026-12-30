package com.androidaccelerator.p10.ch02.switchboard

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.http.GET
import java.lang.reflect.Type

class SwitchboardTest {
    data class Song(val title: String)
    interface SongApi {
        @GET("song") suspend fun song(): ApiResult<Song>
        @GET("song") suspend fun plain(): Song
    }

    private val server = MockWebServer()
    @BeforeTest fun open() = server.start()
    @AfterTest fun close() = server.close()

    private val songs = object : Converter.Factory() {
        override fun responseBodyConverter(type: Type, annotations: Array<out Annotation>, retrofit: Retrofit): Converter<ResponseBody, *>? =
            if (type != Song::class.java) null else Converter<ResponseBody, Song> { body ->
                body.string().let { if (it.startsWith("song:")) Song(it.removePrefix("song:")) else error("not a song") }
            }
    }
    private val api by lazy {
        Retrofit.Builder().baseUrl(server.url("/")).addConverterFactory(songs).addCallAdapterFactory(ApiResultAdapterFactory()).build().create(SongApi::class.java)
    }

    @Test fun `1 a good answer is Ok`() = runBlocking { server.enqueue(MockResponse(body = "song:Rain")); assertEquals(ApiResult.Ok(Song("Rain")), api.song()) }

    @Test fun `2 a 404 is a value, with its body`() = runBlocking { server.enqueue(MockResponse(code = 404, body = "no such song")); assertEquals(ApiResult.HttpError(404, "no such song"), api.song()) }

    @Test fun `3 no server is a value`() = runBlocking { val a = api; server.close(); assertIs<ApiResult.NoConnection>(a.song()); Unit }

    @Test fun `4 nonsense in the body is a value`() = runBlocking { server.enqueue(MockResponse(body = "<html>Wi-Fi login</html>")); assertIs<ApiResult.Unreadable>(api.song()); Unit }

    @Test fun `5 other methods stay as they were`() = runBlocking { server.enqueue(MockResponse(body = "song:Rain")); assertEquals(Song("Rain"), api.plain()) }

    private fun OkHttpClient.send(path: String = "/", method: String = "GET", host: String? = null) = newCall(
        Request(server.url(path).let { url -> host?.let { url.newBuilder().host(it).build() } ?: url }, method = method, body = if (method == "GET") null else "x".toRequestBody()),
    ).execute().use { it.code }

    @Test fun `6 the key goes only to our host`() {
        repeat(2) { server.enqueue(MockResponse()) }
        val client = OkHttpClient.Builder().addInterceptor(ApiKeyInterceptor(server.hostName, "s3cret")).dns { listOf(java.net.InetAddress.getLoopbackAddress()) }.build()
        client.send(); client.send(host = "images.test")
        assertEquals("s3cret", server.takeRequest().headers["X-Api-Key"]); assertNull(server.takeRequest().headers["X-Api-Key"])
    }

    private fun busy() = MockResponse.Builder().code(503).setHeader("Retry-After", "2").build()
    private val slept = mutableListOf<Long>()
    private val retrying = OkHttpClient.Builder().addInterceptor(RetryAfterInterceptor(3) { slept += it }).build()

    @Test fun `7 waits as long as the server says, and gives up at some point`() {
        repeat(5) { server.enqueue(busy()) }
        assertEquals(503, retrying.send()); assertEquals(listOf(2L, 2L), slept); assertEquals(3, server.requestCount)
    }

    @Test fun `8 a POST isn't repeated`() { repeat(2) { server.enqueue(busy()) }; assertEquals(503, retrying.send(method = "POST")); assertEquals(1, server.requestCount) }

    @Test fun `9 the log has everything but the secret`() {
        server.enqueue(MockResponse()); val lines = mutableListOf<String>()
        OkHttpClient.Builder().addInterceptor(ApiKeyInterceptor(server.hostName, "s3cret")).addNetworkInterceptor(WireLog(setOf("x-api-key")) { lines += it }).build().send("/song")
        assertTrue("GET /song → 200" in lines.single()); assertTrue("Accept-Encoding=gzip" in lines.single()); assertFalse("s3cret" in lines.single())
    }
}
