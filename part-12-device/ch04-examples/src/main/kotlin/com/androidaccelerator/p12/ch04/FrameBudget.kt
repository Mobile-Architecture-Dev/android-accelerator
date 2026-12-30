package com.androidaccelerator.p12.ch04

/** How many pictures get lost when the analysis is slower than the camera? */
data class FrameReport(val analyzed: Int, val dropped: Int, val oldestMs: Long)

/** Like STRATEGY_KEEP_ONLY_LATEST: one picture is being looked at, and the newest one waits. */
fun keepOnlyLatest(frames: Int, everyMs: Long, analysisMs: Long): FrameReport {
    var freeAt = 0L; var analyzed = 0; var oldest = 0L
    var waiting: Long? = null
    for (i in 0 until frames) {
        val now = i * everyMs
        val before = waiting
        if (before != null && freeAt <= now) { // it was picked up in the meantime
            oldest = maxOf(oldest, freeAt - before); analyzed++; freeAt += analysisMs; waiting = null
        }
        if (freeAt <= now) { analyzed++; freeAt = now + analysisMs } else waiting = now
    }
    return FrameReport(analyzed, frames - analyzed, oldest)
}
