package com.androidaccelerator.p12.ch01.courier

/** Takes every position from the phone, keeps the good ones, and hands them out in batches. */
class RouteRecorder(private val rules: Rules = Rules()) {

    /** True when the position was kept. */
    // TODO: too inaccurate, impossibly fast, or no real step? Then it doesn't count.
    fun offer(fix: Fix): Boolean = false

    /** The next batch to send, or null. The same one again until [confirm] was called. */
    // TODO: when is a batch ready?
    fun nextBatch(nowMs: Long): Batch? = null

    fun confirm(batchId: Long) = Unit
}
