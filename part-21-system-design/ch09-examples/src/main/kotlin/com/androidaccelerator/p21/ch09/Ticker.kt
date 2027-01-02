package com.androidaccelerator.p21.ch09

import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

data class Tick(val symbol: String, val cents: Long, val sequence: Long)

/** Keeps the newest price per symbol, and hands over what has changed every [periodMillis]. */
fun Flow<Tick>.latestPerSymbol(periodMillis: Long): Flow<Map<String, Tick>> = flow {
    coroutineScope {
        val changed = mutableMapOf<String, Tick>()
        val newest = mutableMapOf<String, Long>()
        val reading = launch {
            collect { tick ->
                if (tick.sequence > (newest[tick.symbol] ?: -1)) {
                    newest[tick.symbol] = tick.sequence
                    changed[tick.symbol] = tick
                }
            }
        }
        while (reading.isActive || changed.isNotEmpty()) {
            delay(periodMillis.milliseconds)
            if (changed.isEmpty()) continue
            val batch = changed.toMap()
            changed.clear()
            emit(batch)
        }
    }
}
