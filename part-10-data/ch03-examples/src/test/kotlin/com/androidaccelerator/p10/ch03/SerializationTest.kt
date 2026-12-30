package com.androidaccelerator.p10.ch03

import com.squareup.moshi.JsonDataException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.protobuf.ProtoBuf

@OptIn(ExperimentalSerializationApi::class)
class SerializationTest {
    @Test fun `Gson builds a guest that can't exist`() {
        val guest = withGson("""{"seats":4}""")
        assertNull(guest.name as String?)                          // a String that's null
        assertFailsWith<NullPointerException> { guest.name.length } // 👈 much later, far away
    }

    @Test fun `and it skips your defaults`() = assertEquals(0, withGson("""{"name":"Ada"}""").seats)

    @Test fun `the others complain at the door`() {
        assertFailsWith<JsonDataException> { withMoshi("""{"seats":4}""") }
        assertFailsWith<SerializationException> { withKotlinx("""{"seats":4}""") }
        assertEquals(2, withMoshi("""{"name":"Ada"}""")!!.seats); assertEquals(2, withKotlinx("""{"name":"Ada"}""").seats)
    }

    @Test fun `unknown keys`() {
        val json = """{"name":"Ada","shoeSize":38}"""
        assertEquals("Ada", withGson(json).name); assertEquals("Ada", withMoshi(json)!!.name)
        assertFailsWith<SerializationException> { withKotlinx(json) }
    }

    @Test fun `an unknown message is a message`() {
        val list = chatJson.decodeFromString<List<Message>>("""[{"type":"text","body":"Hi"},{"type":"hologram","depth":3}]""")
        assertEquals(listOf(Message.Text("Hi"), Message.Unsupported("hologram")), list)
    }

    @Test fun `coerceInputValues`() {
        assertEquals(Ticket("1"), chatJson.decodeFromString<Ticket>("""{"id":"1","priority":"APOCALYPSE","note":null}"""))
        assertFailsWith<SerializationException> { Json.decodeFromString<Ticket>("""{"id":"1","priority":"APOCALYPSE"}""") }
    }

    @Test fun `defaults aren't written`() {
        assertEquals("""{"id":"1"}""", Json.encodeToString(Ticket("1")))
        assertEquals("""{"id":"1","priority":"NORMAL","note":""}""", Json { encodeDefaults = true }.encodeToString(Ticket("1")))
    }

    @Test fun `protobuf in both directions`() {
        assertEquals(TripV2(7, "Oslo", 1), ProtoBuf.decodeFromByteArray(ProtoBuf.encodeToByteArray(TripV1(7, "Oslo"))))
        assertEquals(TripV1(7, "Oslo"), ProtoBuf.decodeFromByteArray(ProtoBuf.encodeToByteArray(TripV2(7, "Oslo", 3))))
    }

    @Test fun `a recycled number is a silent lie`() =
        assertEquals("Oslo", ProtoBuf.decodeFromByteArray<TripRecycled>(ProtoBuf.encodeToByteArray(TripV1(7, "Oslo"))).hotel)
}
