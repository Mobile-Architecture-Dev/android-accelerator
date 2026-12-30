package com.androidaccelerator.p10.ch07

import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class Shown<T>(val value: T, val fresh: Boolean)

/** Stale-while-revalidate: show the old one right away, and fetch the new one behind it. */
class SwrCache<K : Any, V : Any>(
    private val freshFor: Duration,
    private val clock: TimeSource.WithComparableMarks = TimeSource.Monotonic,
    private val load: suspend (K) -> V,
) {
    private class Entry<V>(val value: V, val since: ComparableTimeMark)
    private val entries = java.util.concurrent.ConcurrentHashMap<K, Entry<V>>()

    fun get(key: K): Flow<Shown<V>> = flow {
        val old = entries[key]
        val fresh = old != null && old.since.elapsedNow() < freshFor
        if (old != null) emit(Shown(old.value, fresh)) // 👈 no spinner
        if (!fresh) emit(Shown(load(key).also { entries[key] = Entry(it, clock.markNow()) }, fresh = true))
    }

    fun invalidate(key: K) { entries -= key }
}
