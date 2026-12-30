package com.androidaccelerator.p10.ch05

import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** "Full jitter": anything between zero and the exponential limit. */
fun backoff(attempt: Int, base: Duration = 1.seconds, max: Duration = 60.seconds, random: Random = Random): Duration {
    val limit = minOf(max, base * (1L shl attempt.coerceIn(0, 20)).toDouble())
    return random.nextLong(limit.inWholeMilliseconds + 1).milliseconds // 👈 without it, they all come back together
}
