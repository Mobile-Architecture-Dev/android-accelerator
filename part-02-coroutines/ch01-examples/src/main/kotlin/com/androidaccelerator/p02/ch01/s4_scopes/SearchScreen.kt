package com.androidaccelerator.p02.ch01.s4_scopes

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What `viewModelScope` does for you, written by hand. */
class SearchScreen(dispatcher: CoroutineDispatcher) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    var results = 0

    fun search(): Job = scope.launch {
        delay(1_000)
        results = 42
    }

    fun close() = scope.cancel()
}

/** Nobody can cancel this together with the screen. */
class LeakySearchScreen {
    var results = 0

    @OptIn(DelicateCoroutinesApi::class)
    fun search(): Job = GlobalScope.launch {
        delay(1_000)
        results = 42                // holds `this`, although the screen is long gone
    }

    fun close() = Unit
}
