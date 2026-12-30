package com.androidaccelerator.p13.ch02

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import mockwebserver3.junit5.StartStop
import okhttp3.OkHttpClient
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ServerTest {
    @StartStop val server = MockWebServer()

    private val client = OkHttpClient.Builder().readTimeout(200.milliseconds.toJavaDuration()).build()
    private val weather by lazy { WeatherServer(client, server.url("/v1/")) }

    @Test fun `asks the right question`() = runBlocking {
        server.enqueue(MockResponse(body = "80"))
        assertEquals(80, weather.chanceOfRain("São Paulo"))
        assertEquals("/v1/rain?city=S%C3%A3o%20Paulo", server.takeRequest().target)
    }

    @Test fun `tries again when the server is busy`() = runBlocking {
        server.enqueue(MockResponse(code = 503))
        server.enqueue(MockResponse(body = "5"))
        assertEquals(5, weather.chanceOfRain("Cairo"))
        assertEquals(2, server.requestCount)
    }

    @Test fun `gives up when it's our own fault`() = runBlocking {
        server.enqueue(MockResponse(code = 404))
        assertThrows<IOException> { weather.chanceOfRain("Atlantis") }
        assertEquals(1, server.requestCount)
    }

    @Test fun `a server that says nothing`() = runBlocking {
        server.enqueue(MockResponse.Builder().body("80").headersDelay(5, TimeUnit.SECONDS).build())
        val problem = assertThrows<IOException> { weather.chanceOfRain("Oslo") }
        println("SLOW ${problem::class.simpleName}: ${problem.message}")
    }

    @Test fun `a server that hangs up in the middle`() = runBlocking {
        server.enqueue(MockResponse.Builder().body("80 and much more").onResponseBody(SocketEffect.CloseSocket()).build())
        val problem = assertThrows<IOException> { weather.chanceOfRain("Oslo") }
        println("HANGUP ${problem::class.simpleName}: ${problem.message}")
    }
}

class RainLogTest {
    private val log = Room.inMemoryDatabaseBuilder<RainLog>().setDriver(BundledSQLiteDriver()).build()
    @AfterEach fun close() = log.close()

    @Test fun `the query, and not only the Kotlin around it`() = runBlocking {
        log.rain().save(RainyDay("2027-03-01", "Bergen", 30))
        log.rain().save(RainyDay("2027-03-02", "Bergen", 25))
        log.rain().save(RainyDay("2027-03-03", "Cairo", 1))
        log.rain().save(RainyDay("2027-03-04", "Oslo", 60))
        assertEquals(listOf("Oslo", "Bergen"), log.rain().wetterThan(50).first())
    }
}
