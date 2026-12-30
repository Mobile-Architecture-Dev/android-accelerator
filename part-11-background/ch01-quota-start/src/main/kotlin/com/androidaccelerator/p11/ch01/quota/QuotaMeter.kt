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
        // This counts every run since the app was installed. TODO: only the part inside the window.
        return runs.fold(Duration.ZERO) { sum, run -> sum + (run.end - run.start) }
    }

    fun left(now: Duration): Duration = (bucket.allowed - used(now)).coerceAtLeast(Duration.ZERO)

    /** The first moment with room for the whole job, or null when it can never fit. */
    fun nextStart(now: Duration, length: Duration): Duration? {
        // TODO: find the first moment at which enough old minutes have left the window.
        return now
    }
}
