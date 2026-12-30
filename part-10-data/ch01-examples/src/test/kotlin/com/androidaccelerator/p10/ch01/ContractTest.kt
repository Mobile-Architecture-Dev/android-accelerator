package com.androidaccelerator.p10.ch01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class ContractTest {
    private val fromTheFuture = """{"items":[{"id":"p1","status":"in_drone","altitude":120}],"nextCursor":"abc"}"""

    @Test fun `an old app survives a new server`() {
        val page = tolerantJson.decodeFromString<Page<Parcel>>(fromTheFuture)
        assertEquals(ParcelState.UNKNOWN, page.items.single().state())
    }

    @Test fun `the default of the library is strict`() {
        assertFailsWith<SerializationException> { Json.decodeFromString<Page<Parcel>>(fromTheFuture) }
    }

    @Test fun `with an offset, one comes twice`() {
        val server = NewsServer(1..100)
        val first = server.byOffset(0, 10)
        server.publish(101) // somebody writes while the user reads
        val second = server.byOffset(10, 10)
        assertEquals(listOf(91), first.intersect(second.toSet()).toList())
    }

    @Test fun `with a cursor, none does`() {
        val server = NewsServer(1..100)
        val first = server.byCursor(null, 10)
        server.publish(101)
        val second = server.byCursor(first.last(), 10)
        assertTrue(first.intersect(second.toSet()).isEmpty()); assertEquals(90, second.first())
    }

    @Test fun `size of 200 quotes`() {
        val s = sizes(); println("SIZES $s")
        assertTrue(s.getValue("proto") < s.getValue("json") / 2)
        assertTrue(s.getValue("json+gzip") < s.getValue("json") / 2)
    }
}
