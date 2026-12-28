package com.androidaccelerator.p02.ch02.escape

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withTimeout
import java.io.IOException

/** `screen` works like `viewModelScope`: a SupervisorJob, and no exception handler. */
class Room(val number: Int, val play: (screen: CoroutineScope, say: (String) -> Unit) -> Unit)

private suspend fun boom(): String {
    delay(20)
    throw IOException("boom")
}

val rooms = listOf(
    Room(1) { screen, say ->
        try {
            screen.launch { boom() }
        } catch (e: IOException) {
            say("caught")
        }
    },
    Room(2) { screen, say ->
        screen.launch {
            try { boom() } catch (e: IOException) { say("caught") }
        }
    },
    Room(3) { screen, _ ->
        screen.async { boom() }
    },
    Room(4) { screen, say ->
        screen.launch {
            val result = async { boom() }
            try { result.await() } catch (e: IOException) { say("caught") }
        }
    },
    Room(5) { screen, say ->
        screen.launch {
            try {
                coroutineScope { async { boom() }.await() }
            } catch (e: IOException) {
                say("caught")
            }
        }
    },
    Room(6) { screen, say ->
        screen.launch {
            supervisorScope {
                launch { boom() }
                launch { delay(50); say("sibling finished") }
            }
        }
    },
    Room(7) { screen, say ->
        val handler = CoroutineExceptionHandler { _, _ -> say("handler") }
        screen.launch {
            launch(handler) { boom() }
        }
    },
    Room(8) { screen, say ->
        val handler = CoroutineExceptionHandler { _, _ -> say("handler") }
        screen.launch(handler) {
            launch { boom() }
        }
    },
    Room(9) { screen, say ->
        screen.launch {
            withTimeout(50) { delay(1_000) }
            say("done")
        }
    },
    Room(10) { screen, say ->
        screen.launch {
            supervisorScope {
                val result = async { boom() }
                try { result.await() } catch (e: IOException) { say("caught") }
            }
        }
    },
)
