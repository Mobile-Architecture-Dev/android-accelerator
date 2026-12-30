package com.androidaccelerator.p11.ch01.quota

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** The public numbers for regular jobs. Google says they are approximate and can change. */
enum class Bucket(val allowed: Duration, val window: Duration) {
    ACTIVE(20.minutes, 1.hours),
    WORKING_SET(10.minutes, 4.hours),
    FREQUENT(10.minutes, 12.hours),
    RARE(10.minutes, 24.hours),
}

/** One job run. Times are counted from any fixed moment, such as midnight. */
data class Run(val start: Duration, val end: Duration)
