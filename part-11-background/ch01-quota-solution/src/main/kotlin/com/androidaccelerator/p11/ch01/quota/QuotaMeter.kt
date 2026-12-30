package com.androidaccelerator.p11.ch01.quota

import kotlin.time.Duration

/** Answers two questions: how much time is left, and when can a job of this length start? */
class QuotaMeter(private var bucket: Bucket) {
    private val runs = mutableListOf<Run>()

    fun record(run: Run) {
        runs += run
    }

    fun moveTo(newBucket: Bucket) {
        bucket = newBucket
    }

    /** The minutes that jobs used inside the window that ends now. */
    fun used(now: Duration): Duration {
        val windowStart = now - bucket.window
        return runs.fold(Duration.ZERO) { sum, run ->
            val inside = minOf(run.end, now) - maxOf(run.start, windowStart)
            sum + inside.coerceAtLeast(Duration.ZERO)
        }
    }

    fun left(now: Duration): Duration = (bucket.allowed - used(now)).coerceAtLeast(Duration.ZERO)

    /** The first moment with room for the whole job, or null when it can never fit. */
    fun nextStart(now: Duration, length: Duration): Duration? {
        if (length > bucket.allowed) return null
        if (left(now) >= length) return now

        // Time comes back only while an old run slides out of the window.
        var missing = length - left(now)
        for (run in runs.sortedBy { it.start }) {
            val leavesFrom = maxOf(run.start + bucket.window, now)
            val leavesUntil = run.end + bucket.window
            val comesBack = (leavesUntil - leavesFrom).coerceAtLeast(Duration.ZERO)
            if (comesBack >= missing) return leavesFrom + missing
            missing -= comesBack
        }
        return null
    }
}
