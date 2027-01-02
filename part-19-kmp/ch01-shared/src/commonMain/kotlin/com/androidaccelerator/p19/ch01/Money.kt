package com.androidaccelerator.p19.ch01

import kotlin.jvm.JvmInline

/** Whole cents. A price is never a Double, on any platform. */
@JvmInline
value class Cents(val value: Long) {
    operator fun plus(other: Cents) = Cents(value + other.value)
    operator fun times(count: Int) = Cents(value * count)
}

/** Takes [percent] off, and rounds half a cent up. One rule, for all the platforms. */
fun Cents.minusPercent(percent: Int): Cents {
    require(percent in 0..100) { "percent must be in 0..100, but was $percent" }
    return Cents((value * (100 - percent) + 50) / 100)
}
