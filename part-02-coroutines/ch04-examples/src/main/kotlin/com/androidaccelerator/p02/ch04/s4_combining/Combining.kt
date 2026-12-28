package com.androidaccelerator.p02.ch04.s4_combining

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.zip

/** A new number every 100 ms: at 100, 200 and 300. */
val numbers: Flow<String> = flowOf("1", "2", "3").onEach { delay(100) }

/** A new letter every 250 ms: at 250 and 500. */
val letters: Flow<String> = flowOf("A", "B").onEach { delay(250) }

val zipped = numbers.zip(letters) { n, l -> n + l }          // 1A, 2B
val combined = numbers.combine(letters) { n, l -> n + l }    // 2A, 3A, 3B
val merged = merge(numbers, letters)                         // 1, 2, A, 3, B

/** Two answers for each request: one after 200 ms, one after 400 ms. */
fun answers(query: String): Flow<String> = flow {
    delay(200)
    emit("$query: cache")
    delay(200)
    emit("$query: network")
}
