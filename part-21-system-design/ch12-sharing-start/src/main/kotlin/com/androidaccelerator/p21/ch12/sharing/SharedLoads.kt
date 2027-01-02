package com.androidaccelerator.p21.ch12.sharing

import kotlinx.coroutines.CoroutineScope

/** One download per caller. Ten avatars of the same person: ten downloads. Yours to repair. */
class SharedLoads<K : Any, V>(
    private val scope: CoroutineScope,
    private val load: suspend (K) -> V,
) : Sharing<K, V> {
    override var running = 0
        private set

    override suspend fun get(key: K): V {
        running++
        return load(key).also { running-- }
    }
}
