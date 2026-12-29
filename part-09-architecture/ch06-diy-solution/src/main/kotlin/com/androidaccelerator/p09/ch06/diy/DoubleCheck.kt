package com.androidaccelerator.p09.ch06.diy

fun interface Provider<T> { fun get(): T }

/** Asks the real provider once, and then always gives the same answer. Also when 32 threads come at the same time. */
class DoubleCheck<T> private constructor(private var source: Provider<T>?) : Provider<T> {
    @Volatile private var instance: Any? = EMPTY

    @Suppress("UNCHECKED_CAST")
    override fun get(): T {
        val first = instance
        if (first !== EMPTY) return first as T // 👈 the way of nearly all calls: one read, and no lock
        synchronized(this) {
            if (instance === EMPTY) { // 👈 someone else may have been faster while we were waiting
                instance = source!!.get()
                source = null // 👈 the recipe and all that hangs on it can go
            }
            return instance as T
        }
    }

    companion object {
        private val EMPTY = Any() // 👈 not null, because null is a possible answer
        fun <T> of(source: Provider<T>): Provider<T> = source as? DoubleCheck<T> ?: DoubleCheck(source)
    }
}
