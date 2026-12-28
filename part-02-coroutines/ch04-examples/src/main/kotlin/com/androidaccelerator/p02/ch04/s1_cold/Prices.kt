package com.androidaccelerator.p02.ch04.s1_cold

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** A recipe, not a meal: nothing runs before somebody collects. */
fun prices(log: MutableList<String>): Flow<Int> = flow {
    log += "connect"
    emit(100)
    delay(1_000)
    emit(105)
    log += "done"
}
