package com.androidaccelerator.p13.ch01

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class ReminderTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val fifth = Delivery("Ada", LocalDate.of(2027, 3, 5))
    private val sixth = Delivery("Bo", LocalDate.of(2027, 3, 6))

    private fun clockAt(time: String) = Clock.fixed(Instant.parse(time), zone)

    @Test fun `in the morning`() = runTest {
        val reminder = Reminder({ listOf(fifth, sixth) }, clockAt("2027-03-05T03:00:00Z"), StandardTestDispatcher(testScheduler))
        assertEquals("Good morning! 1 deliveries today", reminder.text())
    }

    @Test fun `one minute after midnight in India, it's still yesterday in London`() = runTest {
        val reminder = Reminder({ listOf(sixth) }, clockAt("2027-03-05T18:31:00Z"), StandardTestDispatcher(testScheduler))
        assertEquals("Good morning! 1 deliveries today", reminder.text())
    }
}
