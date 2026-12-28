package com.androidaccelerator.p03.ch05

import android.os.Debug

data class GcStats(val collections: Long, val millis: Long, val blocking: Long, val allocatedKb: Long) {
    operator fun minus(before: GcStats) = GcStats(
        collections - before.collections, millis - before.millis, blocking - before.blocking, allocatedKb - before.allocatedKb,
    )
}

fun gcStats() = GcStats(
    collections = stat("art.gc.gc-count"),
    millis = stat("art.gc.gc-time"),
    blocking = stat("art.gc.blocking-gc-count"),
    allocatedKb = stat("art.gc.bytes-allocated") / 1024,
)

private fun stat(name: String) = Debug.getRuntimeStat(name).toLong()

inline fun gcDuring(work: () -> Unit): GcStats {
    val before = gcStats()
    work()
    return gcStats() - before
}
