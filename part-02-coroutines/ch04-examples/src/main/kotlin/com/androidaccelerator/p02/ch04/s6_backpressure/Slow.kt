package com.androidaccelerator.p02.ch04.s6_backpressure

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Five values, 100 ms apart. */
val ticks: Flow<Int> = flow {
    repeat(5) {
        delay(100)
        emit(it + 1)
    }
}

/** Needs 300 ms for each value. */
suspend fun draw(tick: Int, drawn: MutableList<Int>) {
    delay(300)
    drawn += tick
}
