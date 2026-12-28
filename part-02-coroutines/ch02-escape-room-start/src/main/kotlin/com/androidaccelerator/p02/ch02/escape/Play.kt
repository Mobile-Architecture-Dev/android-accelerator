package com.androidaccelerator.p02.ch02.escape

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import java.util.Collections

enum class Prediction { CRASH, NO_CRASH, NOT_SURE_YET }

data class Outcome(val crashed: Boolean, val said: List<String>)

/** Runs one room. "Crash" means: the exception reached the thread's uncaught-exception handler. */
fun run(room: Room): Outcome {
    val said = Collections.synchronizedList(mutableListOf<String>())
    val crashes = Collections.synchronizedList(mutableListOf<Throwable>())
    val before = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { _, e -> crashes += e }
    try {
        val screen = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        room.play(screen) { said += it }
        runBlocking { screen.coroutineContext.job.children.forEach { it.join() } }
    } finally {
        Thread.setDefaultUncaughtExceptionHandler(before)
    }
    return Outcome(crashed = crashes.isNotEmpty(), said = said.toList())
}

fun main() = rooms.forEach { room ->
    val outcome = run(room)
    println("Room ${room.number}: ${if (outcome.crashed) "CRASH   " else "no crash"} ${outcome.said}")
}
