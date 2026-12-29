package com.androidaccelerator.p09.ch05.courier

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class CourierTest {
    private val seen = mutableListOf<Request>()
    private var answers = ArrayDeque<Response>()
    private val server = Interceptor { chain -> seen += chain.request; answers.removeFirstOrNull() ?: Response(200, "ok ${seen.size}") }
    private fun client(vararg stations: Interceptor) = Client(stations.toList() + server)
    private val get = Request("GET", "/songs")

    @Test fun `1 the last station answers`() = assertEquals("ok 1", client().send(get).body)

    @Test fun `2 down in order, back in reverse`() {
        val log = mutableListOf<String>()
        fun trace(name: String) = Interceptor { chain -> log += "$name down"; chain.proceed(chain.request).also { log += "$name up" } }
        client(trace("A"), trace("B")).send(get)
        assertEquals(listOf("A down", "B down", "B up", "A up"), log)
    }

    @Test fun `3 a station can change the request`() {
        client(TokenStation { "abc" }).send(get)
        assertEquals("Bearer abc", seen.single().headers["Authorization"]); assertEquals(emptyMap(), get.headers)
    }

    @Test fun `4 a station can ask several times`() {
        answers += listOf(Response(503, ""), Response(503, ""), Response(200, "finally"))
        assertEquals("finally", client(RetryStation(3)).send(get).body); assertEquals(3, seen.size)
    }

    @Test fun `5 but not forever, and never for a POST`() {
        repeat(9) { answers += Response(503, "") }
        assertEquals(503, client(RetryStation(3)).send(get).code); assertEquals(3, seen.size)
        client(RetryStation(3)).send(Request("POST", "/songs")); assertEquals(4, seen.size)
    }

    @Test fun `6 a station can answer by itself`() {
        val client = client(CacheStation())
        assertSame(client.send(get), client.send(get)); assertEquals(1, seen.size)
        client.send(Request("GET", "/albums")); assertEquals(2, seen.size)
    }

    @Test fun `7 a mistake isn't worth keeping`() {
        answers += Response(500, "oops")
        val client = client(CacheStation())
        client.send(get); assertEquals("ok 2", client.send(get).body)
    }

    @Test fun `8 behind the end, there's nothing`() { assertFailsWith<IllegalStateException> { Client(listOf(TokenStation { "" })).send(get) } }

    private interface Songs {
        @Get("/songs/{}") fun song(id: Int): String
        @Get("/artists/{}/songs/{}") fun songOf(artist: String, id: Int): String
        fun forgotten(): String
    }

    @Test fun `9 an interface without a class`() {
        val songs = client().create(Songs::class.java)
        assertEquals("ok 1", songs.song(7)); songs.songOf("abba", 3)
        assertEquals(listOf("/songs/7", "/artists/abba/songs/3"), seen.map { it.path })
    }

    @Test fun `10 and it behaves like an object, too`() {
        val songs = client().create(Songs::class.java)
        assertEquals(songs, songs); assertEquals("Songs, made by courier", songs.toString()); songs.hashCode()
        assertEquals(0, seen.size)
        assertEquals("forgotten has no @Get", assertFailsWith<IllegalArgumentException> { songs.forgotten() }.message)
    }
}
