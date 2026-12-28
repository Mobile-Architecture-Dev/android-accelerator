package com.androidaccelerator.p02.ch05.s1_hot

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flow

/** Cold: each listener starts at the first minute. */
val podcast: Flow<String> = flow {
    for (minute in 1..3) {
        emit("minute $minute")
        delay(1_000)
    }
}

/** Hot: it's on the air, whether somebody listens or not. */
class Radio {
    private val _program = MutableSharedFlow<String>()
    val program: SharedFlow<String> = _program.asSharedFlow()

    suspend fun broadcast() {
        for (minute in 1..3) {
            _program.emit("minute $minute")
            delay(1_000)
        }
    }
}
