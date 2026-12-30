package com.androidaccelerator.p10.ch04

import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** Remembers when a token ends, on a clock that nobody can change in the settings. */
class Expiry(expiresIn: Duration, clock: TimeSource.WithComparableMarks, private val margin: Duration = 60.seconds) {
    private val end: ComparableTimeMark = clock.markNow() + expiresIn // 👈 "expires_in", and not "exp"

    fun isDue(): Boolean = (end - margin).hasPassedNow()
}
