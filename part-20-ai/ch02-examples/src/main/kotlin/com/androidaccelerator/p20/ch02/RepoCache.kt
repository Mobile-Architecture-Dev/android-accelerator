package com.androidaccelerator.p20.ch02

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Looks like a cache. Two screens at the same time still load twice. */
class DraftCache<T : Any>(private val load: suspend () -> T) {
    private var value: T? = null

    suspend fun get(): T = value ?: load().also { value = it }
}

class Cache<T : Any>(private val load: suspend () -> T) {
    private val lock = Mutex()
    private var value: T? = null

    suspend fun get(): T = lock.withLock { value ?: load().also { value = it } }
}
