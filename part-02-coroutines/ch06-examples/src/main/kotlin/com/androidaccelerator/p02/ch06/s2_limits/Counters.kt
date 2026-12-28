package com.androidaccelerator.p02.ch06.s2_limits

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface Counter {
    val count: Int
    suspend fun increment()
}

/** Loses updates as soon as two threads are involved. */
class BrokenCounter : Counter {
    override var count = 0
        private set

    override suspend fun increment() { count++ }
}

/** Way 1: an atomic update. */
class AtomicCounter : Counter {
    private val state = MutableStateFlow(0)
    override val count get() = state.value

    override suspend fun increment() = state.update { it + 1 }
}

/** Way 2: a lock that suspends. */
class MutexCounter : Counter {
    private val mutex = Mutex()
    @Volatile override var count = 0
        private set

    override suspend fun increment() = mutex.withLock { count++; Unit }
}

/** Way 3: only one coroutine at a time gets in. */
class ConfinedCounter(dispatcher: CoroutineDispatcher) : Counter {
    private val single = dispatcher.limitedParallelism(1)
    @Volatile override var count = 0
        private set

    override suspend fun increment() = withContext(single) { count++; Unit }
}
