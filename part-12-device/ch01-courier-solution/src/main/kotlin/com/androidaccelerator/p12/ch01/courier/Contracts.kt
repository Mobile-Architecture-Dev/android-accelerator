package com.androidaccelerator.p12.ch01.courier

import kotlin.math.hypot

/** One position. x and y are meters from the bakery, so nobody needs a map formula here. */
data class Fix(val x: Double, val y: Double, val accuracy: Double, val atMs: Long) {
    fun metersTo(other: Fix): Double = hypot(x - other.x, y - other.y)
}

data class Batch(val id: Long, val fixes: List<Fix>)

data class Rules(
    /** Worse than this, and the position is useless. In meters. */
    val worstAccuracy: Double = 50.0,
    /** Nobody delivers bread faster than this. In meters per second. */
    val topSpeed: Double = 40.0,
    /** Smaller steps are noise. In meters. */
    val smallestStep: Double = 10.0,
    /** Even while standing still, there is one position in this time. */
    val heartbeatMs: Long = 60_000,
    /** This many impossible positions in a row, and the old one was the wrong one. */
    val changeMindAfter: Int = 3,
    val batchSize: Int = 5,
    val longestWaitMs: Long = 30_000,
    /** The most positions that are kept while there is no network. */
    val capacity: Int = 100,
)
