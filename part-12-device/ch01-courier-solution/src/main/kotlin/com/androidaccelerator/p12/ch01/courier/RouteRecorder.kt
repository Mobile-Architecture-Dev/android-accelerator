package com.androidaccelerator.p12.ch01.courier

/** Takes every position from the phone, keeps the good ones, and hands them out in batches. */
class RouteRecorder(private val rules: Rules = Rules()) {
    private val waiting = ArrayDeque<Fix>()
    private var last: Fix? = null
    private var impossible = 0
    private var open: Batch? = null
    private var nextId = 1L

    /** True when the position was kept. */
    fun offer(fix: Fix): Boolean {
        if (fix.accuracy > rules.worstAccuracy) return false
        val before = last
        if (before != null) {
            val ms = fix.atMs - before.atMs
            if (ms <= 0) return false
            val meters = before.metersTo(fix)
            if (meters / (ms / 1000.0) > rules.topSpeed && ++impossible < rules.changeMindAfter) return false
            if (meters < rules.smallestStep && ms < rules.heartbeatMs) { impossible = 0; return false }
        }
        impossible = 0
        last = fix
        waiting.addLast(fix)
        if (waiting.size > rules.capacity) thinOut()
        return true
    }

    /** The next batch to send, or null. The same one again until [confirm] was called. */
    fun nextBatch(nowMs: Long): Batch? {
        open?.let { return it }
        val oldest = waiting.firstOrNull() ?: return null
        if (waiting.size < rules.batchSize && nowMs - oldest.atMs < rules.longestWaitMs) return null
        val fixes = List(minOf(rules.batchSize, waiting.size)) { waiting.removeFirst() }
        return Batch(nextId++, fixes).also { open = it }
    }

    fun confirm(batchId: Long) {
        if (open?.id == batchId) open = null
    }

    /** Every second position goes. The route keeps its shape, and the newest one always stays. */
    private fun thinOut() {
        val newest = waiting.last()
        val kept = waiting.filterIndexed { index, fix -> index % 2 == 0 || fix == newest }
        waiting.clear()
        waiting.addAll(kept)
    }
}
