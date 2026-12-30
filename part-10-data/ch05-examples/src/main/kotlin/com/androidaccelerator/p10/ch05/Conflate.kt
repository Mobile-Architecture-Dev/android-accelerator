package com.androidaccelerator.p10.ch05

import kotlin.time.Duration
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.runningFold

data class Tick(val symbol: String, val price: Long)

/** 500 prices per second come in, a few pictures per second go out. The last price always arrives. */
fun Flow<Tick>.asBoard(every: Duration): Flow<Map<String, Long>> = flow {
    runningFold(emptyMap<String, Long>()) { board, tick -> board + (tick.symbol to tick.price) }
        .conflate()                                  // 👈 keep only the newest board
        .collect { emit(it); delay(every) }
}
