package com.androidaccelerator.p01.ch05.counter

import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class SynchronizedCounter : OrderCounter {
    private val lock = Any()
    private var count = 0
    override fun increment() { synchronized(lock) { count++ } }
    override fun value(): Int = synchronized(lock) { count }
}

class LockCounter : OrderCounter {
    private val lock = ReentrantLock()
    private var count = 0
    override fun increment() { lock.withLock { count++ } }
    override fun value(): Int = lock.withLock { count }
}

class AtomicCounter : OrderCounter {
    private val count = AtomicInteger()
    override fun increment() { count.incrementAndGet() }
    override fun value(): Int = count.get()
}

class ConfinedCounter : OrderCounter, AutoCloseable {
    private val owner = Executors.newSingleThreadExecutor()
    private var count = 0                       // only the owner thread touches this
    override fun increment() { owner.execute { count++ } }
    override fun value(): Int = owner.submit(Callable { count }).get()
    override fun close() = owner.shutdown()
}
