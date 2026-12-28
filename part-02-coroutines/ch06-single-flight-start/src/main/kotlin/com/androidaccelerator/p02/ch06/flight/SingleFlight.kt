package com.androidaccelerator.p02.ch06.flight

import kotlinx.coroutines.CoroutineScope

/** Loads the value for a key. Callers who come while it's loading should share the request. */
class SingleFlight<K, V>(private val scope: CoroutineScope, private val load: suspend (K) -> V) {
    suspend fun get(key: K): V = load(key)       // TODO: ten callers, ten requests
}
