package com.androidaccelerator.p21.ch12.sharing

import kotlinx.coroutines.CoroutineScope

/** Loads something for everybody who asks for the same key at the same time. */
interface Sharing<K : Any, V> {
    suspend fun get(key: K): V

    /** How many loads are running right now. */
    val running: Int
}

typealias SharingFactory<K, V> = (scope: CoroutineScope, load: suspend (K) -> V) -> Sharing<K, V>
