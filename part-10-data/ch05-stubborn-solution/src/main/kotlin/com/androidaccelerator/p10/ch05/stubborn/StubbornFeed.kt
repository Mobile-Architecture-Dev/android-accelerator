package com.androidaccelerator.p10.ch05.stubborn

import java.io.IOException
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class StubbornFeed(private val line: Line, private val random: Random = Random, private var last: Long = 0) {
    /** Connected while [visible] is true, and only then. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun events(visible: Flow<Boolean>): Flow<Event> =
        visible.flatMapLatest { if (it) connectedForEver() else emptyFlow() } // 👈 false → cancelled → the socket is closed

    private fun connectedForEver(): Flow<Event> = flow {
        var attempt = 0
        while (true) {
            try {
                line.connect(after = last).collect { message ->
                    attempt = 0                                  // a *message* proves it, a handshake doesn't
                    if (message.seq <= last) return@collect      // a double
                    if (message.seq > last + 1) throw GapFound() // something's missing: ask again from [last]
                    last = message.seq
                    emit(Event.Received(message))
                }
            } catch (e: GapFound) {
                // same treatment as a broken line
            } catch (e: IOException) {
                // expected. This is mobile
            }
            attempt++
            emit(Event.Waiting(attempt))
            delay(waitBefore(attempt))
        }
    }

    private fun waitBefore(attempt: Int) = random.nextLong(minOf(60_000L, 1_000L shl (attempt - 1).coerceAtMost(10)) + 1).milliseconds

    private class GapFound : Exception()
}
