package com.androidaccelerator.p02.ch04.s2_operators

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException

sealed interface Weather {
    data object Loading : Weather
    data class Ready(val text: String) : Weather
    data object Offline : Weather
}

fun weather(temperatures: Flow<Int>): Flow<Weather> = temperatures
    .map<Int, Weather> { Weather.Ready("$it °C") }
    .onStart { emit(Weather.Loading) }
    .catch { e ->
        if (e !is IOException) throw e           // a bug should stay visible
        emit(Weather.Offline)
    }

/** Waits 1 s, 2 s, 4 s. Then it gives up, and the exception goes on downstream. */
fun <T> Flow<T>.retryWithBackoff(times: Int = 3): Flow<T> = retryWhen { cause, attempt ->
    val again = cause is IOException && attempt < times
    if (again) delay(1_000L shl attempt.toInt())
    again
}
