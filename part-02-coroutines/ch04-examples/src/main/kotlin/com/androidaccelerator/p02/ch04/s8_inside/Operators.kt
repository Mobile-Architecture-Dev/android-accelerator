package com.androidaccelerator.p02.ch04.s8_inside

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow

fun <T, R> Flow<T>.myMap(transform: suspend (T) -> R): Flow<R> = flow {
    collect { value -> emit(transform(value)) }
}

fun <T> Flow<T>.myFilter(predicate: suspend (T) -> Boolean): Flow<T> = flow {
    collect { value -> if (predicate(value)) emit(value) }
}

/** Each new value cancels the waiting of the one before. */
fun <T> Flow<T>.myDebounce(millis: Long): Flow<T> = channelFlow {
    collectLatest { value ->
        delay(millis)
        send(value)
    }
}
