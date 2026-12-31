package com.androidaccelerator.p17.ch04

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** What an app that was built two years ago does with today's answers. */
class OldClientsTest {
    enum class Status { UNKNOWN, PLACED, SHIPPED }
    @Serializable data class Order(val id: String, val total: Int, val status: Status = Status.UNKNOWN)

    private val strict = Json
    private val tolerant = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    @Test fun `a new field breaks a strict client`() {
        val answer = """{"id":"a","total":5,"status":"PLACED","gift":true}"""
        assertFailsWith<SerializationException> { strict.decodeFromString<Order>(answer) }
        assertEquals(Order("a", 5, Status.PLACED), tolerant.decodeFromString(answer))
    }

    @Test fun `a new value of an enum is a breaking change, unless there's a default`() {
        val answer = """{"id":"a","total":5,"status":"PARTLY_SHIPPED"}"""
        assertFailsWith<SerializationException> { strict.decodeFromString<Order>(answer) }
        assertEquals(Status.UNKNOWN, tolerant.decodeFromString<Order>(answer).status)
    }

    @Test fun `no setting helps against a field that's gone, or has another type`() {
        assertFailsWith<SerializationException> { tolerant.decodeFromString<Order>("""{"id":"a","status":"PLACED"}""") }
        assertFailsWith<SerializationException> { tolerant.decodeFromString<Order>("""{"id":"a","total":{"cents":500},"status":"PLACED"}""") }
    }

    @Test fun `the long tail has a price`() {
        val sessions = mapOf(30 to 300L, 35 to 200L, 38 to 1_500L, 40 to 8_000L, 41 to 90_000L)
        assertEquals(0.005, lostShare(sessions, 38))
        assertEquals(0.02, lostShare(sessions, 40))
        assertEquals(38, affordableMinimum(sessions, budget = 0.005))
    }

    @Test fun `a timetable`() {
        val trains = timetable(LocalDate.of(2027, 1, 1), first = 3, trains = 3)
        trains.forEach(::println)
        assertEquals(LocalDate.of(2027, 1, 4), trains[0].cut)
        assertEquals(trains[1].cut.plusDays(1), trains[0].full) // The last step of 4.3 is one day after the cut of 4.4.
        assertEquals(DayOfWeek.TUESDAY, trains[0].rollout.dayOfWeek)
    }
}
