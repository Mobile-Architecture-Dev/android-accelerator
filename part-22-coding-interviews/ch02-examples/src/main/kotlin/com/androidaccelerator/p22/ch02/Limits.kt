package com.androidaccelerator.p22.ch02

import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A bucket with [capacity] tokens, refilled steadily. Each call takes one. */
class TokenBucket(
    private val capacity: Int,
    private val perSecond: Double,
    private val nowNanos: () -> Long = System::nanoTime,
) {
    private var tokens = capacity.toDouble()
    private var last = nowNanos()

    @Synchronized fun tryTake(): Boolean {
        val now = nowNanos()
        tokens = minOf(capacity.toDouble(), tokens + (now - last) / 1e9 * perSecond) // 👈 calculated, no timer
        last = now
        if (tokens < 1) return false
        tokens -= 1
        return true
    }
}

/** Waits until it's quiet. Call it from one thread, such as the main thread. */
class Debouncer(private val scope: CoroutineScope, private val quietMillis: Long) {
    private var job: Job? = null

    fun submit(action: suspend () -> Unit) {
        job?.cancel() // 👈 also stops an action that's already running
        job = scope.launch { delay(quietMillis); action() }
    }
}

/** The first one goes through, and then there's a break. */
class Throttle(private val pauseMillis: Long, private val now: () -> Long) {
    private var last: Long? = null

    fun tryRun(action: () -> Unit): Boolean {
        val time = now()
        if (last?.let { time - it < pauseMillis } == true) return false
        last = time
        action()
        return true
    }
}

suspend fun <T> retry(
    times: Int,
    firstDelay: Long = 500,
    maxDelay: Long = 10_000,
    random: Random = Random,
    isWorthIt: (Throwable) -> Boolean,
    block: suspend () -> T,
): T {
    var limit = firstDelay
    repeat(times - 1) {
        try {
            return block()
        } catch (e: CancellationException) {
            throw e // 👈 cancelled isn't failed
        } catch (e: Exception) {
            if (!isWorthIt(e)) throw e
        }
        delay(random.nextLong(limit + 1)) // full jitter: anything from 0 to the limit
        limit = minOf(limit * 2, maxDelay)
    }
    return block() // the last try: whatever happens goes to the caller
}
