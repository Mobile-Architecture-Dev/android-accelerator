package com.androidaccelerator.p22.ch02

import java.util.PriorityQueue
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/** Producers wait when it's full, consumers when it's empty. */
class BoundedBuffer<T>(private val capacity: Int) {
    private val lock = ReentrantLock()
    private val notFull = lock.newCondition()
    private val notEmpty = lock.newCondition()
    private val items = ArrayDeque<T>()

    fun put(item: T): Unit = lock.withLock {
        while (items.size == capacity) notFull.await() // 👈 while, not if
        items.addLast(item)
        notEmpty.signal()
    }

    fun take(): T = lock.withLock {
        while (items.isEmpty()) notEmpty.await()
        items.removeFirst().also { notFull.signal() }
    }
}

/** One thread, one queue sorted by time. That's a HandlerThread, and that's nearly all it is. */
class Conveyor(name: String) {
    private class Task(val at: Long, val number: Long, val work: () -> Unit)

    private val lock = ReentrantLock()
    private val changed = lock.newCondition()
    private val queue = PriorityQueue(compareBy<Task>({ it.at }, { it.number })) // 👈 same time: first come, first served
    private var counter = 0L
    private var closing = false
    private val thread = Thread({ while (true) { val work = next() ?: break; work() } }, name).apply { start() }

    fun post(delayMillis: Long = 0, work: () -> Unit): Boolean = lock.withLock {
        if (closing) return false
        queue += Task(System.nanoTime() + delayMillis * 1_000_000, counter++, work)
        changed.signal()
        true
    }

    /** What's due is still done. What lies in the future is dropped. Like quitSafely(). */
    fun quit() = lock.withLock {
        closing = true
        val now = System.nanoTime()
        queue.removeAll { it.at > now }
        changed.signal()
    }

    fun join() = thread.join()

    private fun next(): (() -> Unit)? = lock.withLock {
        while (true) {
            val first = queue.peek()
            val wait = (first?.at ?: 0) - System.nanoTime()
            when {
                first == null && closing -> return null
                first == null -> changed.await()
                wait <= 0 -> return queue.poll().work
                else -> changed.await(wait, TimeUnit.NANOSECONDS) // 👈 sleeps exactly until the next task
            }
        }
        error("never reached")
    }
}

fun interface Subscription { fun cancel() }

/** Events by type. Nobody is called while a lock is held. */
class EventBus {
    private class Listener(val type: Class<*>, val call: (Any) -> Unit)

    private val listeners = CopyOnWriteArrayList<Listener>()

    fun <E : Any> on(type: Class<E>, call: (E) -> Unit): Subscription {
        val listener = Listener(type) { call(type.cast(it)) }
        listeners += listener
        return Subscription { listeners -= listener } // 👈 whoever subscribes gets the way out, too
    }

    fun publish(event: Any) = listeners.forEach { if (it.type.isInstance(event)) it.call(event) }
}

/** A value with observers. New ones get the current value, and nobody gets an older value after a newer one. */
class Observable<T>(initial: T) {
    private class Versioned<T>(val value: T, val number: Int)
    private inner class Observer(val call: (T) -> Unit) {
        private var seen = -1

        fun offer(next: Versioned<T>): Unit = synchronized(this) {
            if (next.number <= seen) return // 👈 a slow thread is late: skip it
            seen = next.number
            call(next.value)
        }
    }

    private val lock = Any()
    private val observers = CopyOnWriteArrayList<Observer>()
    @Volatile private var current = Versioned(initial, 0)

    var value: T
        get() = current.value
        set(new) {
            val next = synchronized(lock) { Versioned(new, current.number + 1).also { current = it } }
            observers.forEach { it.offer(next) } // 👈 outside of the lock for the value
        }

    fun observe(call: (T) -> Unit): Subscription {
        val observer = Observer(call)
        observers += observer // first in, and then the current value: nothing is missed
        observer.offer(current)
        return Subscription { observers -= observer }
    }
}
