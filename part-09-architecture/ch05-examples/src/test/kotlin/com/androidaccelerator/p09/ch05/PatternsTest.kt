package com.androidaccelerator.p09.ch05

import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import okhttp3.Request
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path

class PatternsTest {
    private val request = Request.Builder().url("https://shop.example/items").build()

    @Test fun `builder and named arguments`() {
        assertEquals(setOf("Mon", "Tue"), Alarm.Builder(7).label("Work").on("Mon").on("Tue").build().days)
        assertFailsWith<IllegalArgumentException> { Alarm.Builder(25).build() }
        assertFailsWith<IllegalArgumentException> { KotlinAlarm(25) }
    }

    @Test fun `factory and adapter`() {
        assertEquals("local", playerFor("file:///song.mp3").name)
        assertEquals(20.0, SensorAdapter(OldAmericanSensor()).celsius())
    }

    @Test fun `the order of the wrappers decides`() {
        val log = mutableListOf<String>(); val remote = RemoteQuotes()
        LoggingQuotes(CachingQuotes(remote), log::add).run { of("ACME"); of("ACME") }
        assertEquals(1, remote.calls); assertEquals(2, log.size)
        log.clear(); CachingQuotes(LoggingQuotes(remote, log::add)).run { of("ACME"); of("ACME") }
        assertEquals(1, log.size) // 👈 the same parts, the other way round
        assertEquals(listOf(400, 400), QuotesFacade {}.pricesOf("ACME", "ACME"))
    }

    @Test fun `strategy`() {
        assertEquals(listOf(500L, 1_000L, 2_000L, null), (1..4).map(doubling::waitMillis)); assertNull(never.waitMillis(1))
    }

    @Test fun `the state knows its buttons`() {
        assertEquals(listOf(Button.Start), Download.Idle.buttons())
        assertEquals(listOf(Button.Pause, Button.Cancel), Download.Running(40).buttons())
        assertEquals(Download.Running(40), Download.Running(40).after(Button.Pause)!!.after(Button.Resume))
        assertEquals(emptyList(), Download.Done.buttons())
    }

    @Test fun `OkHttp goes down in order and comes back in reverse`() {
        val log = mutableListOf<String>()
        val body = client(Trace("A", log), Trace("B", log), Canned("hi"), Trace("never", log)).newCall(request).execute().body.string()
        assertEquals("hi", body)
        assertEquals(listOf("A ↓", "B ↓", "B ↑ 200", "A ↑ 200"), log)
    }

    @Test fun `a log before the token doesn't see the token`() {
        val seen = mutableListOf<String?>()
        val spy = { okhttp3.Interceptor { seen += it.request().header("Authorization"); it.proceed(it.request()) } }
        client(spy(), AddToken { "abc" }, spy(), Canned("")).newCall(request).execute().close()
        assertEquals(listOf(null, "Bearer abc"), seen)
    }

    private interface Shop { @GET("items/{id}") fun item(@Path("id") id: Int): Call<ResponseBody> }

    @Test fun `Retrofit hands out a proxy`() {
        val log = mutableListOf<String>()
        val shop = Retrofit.Builder().baseUrl("https://shop.example/").client(client(okhttp3.Interceptor { log += it.request().url.encodedPath; it.proceed(it.request()) }, Canned("a lamp"))).build().create(Shop::class.java)
        println("CLASS ${shop.javaClass.name}")
        assertTrue(Proxy.isProxyClass(shop.javaClass))
        assertEquals("a lamp", shop.item(7).execute().body()!!.string())
        assertEquals(listOf("/items/7"), log)
    }
}
