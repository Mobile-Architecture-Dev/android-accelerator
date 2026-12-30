package com.androidaccelerator.p10.ch01.frugal

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class FrugalTest {
    private var now = 1_000L
    private val asked = mutableListOf<Map<String, String>>()
    private var next: () -> Answer = { Answer(200, mapOf("Cache-Control" to "max-age=60, stale-if-error=600", "ETag" to "\"a\""), "menu") }
    private val client = FrugalClient({ _, headers -> asked += headers; next() }, { now })

    @Test fun `1 fresh is answered without the network`() {
        assertEquals(Result("menu", Source.NETWORK), client.get("/menu"))
        now += 59
        assertEquals(Result("menu", Source.CACHE), client.get("/menu")); assertEquals(1, asked.size)
    }

    @Test fun `2 stale asks with the ETag`() {
        client.get("/menu"); assertNull(asked.single()["If-None-Match"])
        now += 60; next = { Answer(304, mapOf("Cache-Control" to "max-age=60")) }
        assertEquals(Result("menu", Source.REVALIDATED), client.get("/menu")); assertEquals("\"a\"", asked.last()["If-None-Match"])
    }

    @Test fun `3 a 304 makes it fresh again, and keeps the tag`() {
        client.get("/menu"); now += 60; next = { Answer(304, mapOf("Cache-Control" to "max-age=60")) }; client.get("/menu")
        now += 59; assertEquals(Source.CACHE, client.get("/menu").source)
        now += 1; client.get("/menu"); assertEquals("\"a\"", asked.last()["If-None-Match"])
    }

    @Test fun `4 a new text replaces the old one`() {
        client.get("/menu"); now += 60; next = { Answer(200, mapOf("Cache-Control" to "max-age=60", "ETag" to "\"b\""), "new menu") }
        assertEquals(Result("new menu", Source.NETWORK), client.get("/menu")); assertEquals("new menu", client.get("/menu").body)
    }

    @Test fun `5 no-store isn't stored`() {
        next = { Answer(200, mapOf("Cache-Control" to "no-store"), "balance") }
        repeat(2) { assertEquals(Source.NETWORK, client.get("/balance").source) }; assertEquals(2, asked.size)
    }

    @Test fun `6 no-cache is stored, but asked every time`() {
        next = { Answer(200, mapOf("Cache-Control" to "no-cache", "ETag" to "\"a\""), "cart") }; client.get("/cart")
        next = { Answer(304, mapOf("Cache-Control" to "no-cache")) }
        repeat(2) { assertEquals(Result("cart", Source.REVALIDATED), client.get("/cart")) }
    }

    @Test fun `7 in a tunnel, old is better than nothing, but not for ever`() {
        client.get("/menu"); next = { throw IOException("tunnel") }
        now += 60 + 599; assertEquals(Result("menu", Source.STALE), client.get("/menu"))
        now += 1; assertFailsWith<IOException> { client.get("/menu") }
    }

    @Test fun `8 the same for a server that's on fire`() {
        client.get("/menu"); now += 60; next = { Answer(503) }
        assertEquals(Source.STALE, client.get("/menu").source); assertFailsWith<IOException> { client.get("/other") }
    }

    @Test fun `9 what's gone is gone`() {
        client.get("/menu"); now += 60; next = { Answer(404) }; assertFailsWith<IOException> { client.get("/menu") }
        next = { throw IOException("tunnel") }; assertFailsWith<IOException> { client.get("/menu") }
    }
}
