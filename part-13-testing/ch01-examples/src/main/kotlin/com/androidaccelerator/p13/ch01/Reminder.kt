package com.androidaccelerator.p13.ch01

import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Delivery(val customer: String, val day: LocalDate)

object Database {
    fun deliveries(): List<Delivery> = error("Opens a real database")
}

/** Three things are nailed down in here: the time, the thread, and the database. */
class ReminderBefore {
    suspend fun text(): String = withContext(Dispatchers.IO) {
        val today = Database.deliveries().filter { it.day == LocalDate.now() }
        val greeting = if (LocalTime.now().hour < 12) "Good morning" else "Hello"
        "$greeting! ${today.size} deliveries today"
    }
}

fun interface Deliveries {
    suspend fun all(): List<Delivery>
}

/** The same three things, but they come in through the door. */
class Reminder(
    private val deliveries: Deliveries,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun text(): String = withContext(io) {
        val today = deliveries.all().filter { it.day == LocalDate.now(clock) }
        val greeting = if (LocalTime.now(clock).hour < 12) "Good morning" else "Hello"
        "$greeting! ${today.size} deliveries today"
    }
}
