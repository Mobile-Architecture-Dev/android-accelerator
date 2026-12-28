package com.androidaccelerator.p02.ch05.s5_sharing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** One upstream for all collectors. It stops 5 seconds after the last one has left. */
class WeatherModel(temperatures: Flow<Int>, scope: CoroutineScope) {
    val temperature: StateFlow<Int?> = temperatures.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )
}

/** Each call creates a new StateFlow with its own upstream. */
class ExpensiveModel(private val temperatures: Flow<Int>, private val scope: CoroutineScope) {
    fun temperature(): StateFlow<Int?> =
        temperatures.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)
}
