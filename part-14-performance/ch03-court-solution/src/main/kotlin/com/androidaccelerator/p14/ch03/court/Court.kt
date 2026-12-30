package com.androidaccelerator.p14.ch03.court

/** One frame, as the system reports it. Times in milliseconds since the frame should have begun. */
data class Frame(
    val uiStart: Double,      // when the UI thread really began
    val uiDur: Double,        // input, animation, layout, draw
    val renderDur: Double,    // RenderThread: sync and commands
    val gpuDur: Double,       // starts when the commands are there
    val deadline: Double,     // must be done by then
    val queued: Int = 0,      // finished frames that still wait in front of this one
    val shownLate: Boolean = false, // the screen showed it too late, even though the app was on time
)

enum class Guilty { NOBODY, LATE_START, UI_THREAD, RENDER_THREAD, GPU, FULL_QUEUE, THE_SYSTEM }

data class Report(val frames: Int, val janky: Int, val p50: Double, val p90: Double, val p99: Double, val worst: Guilty)

interface Court {
    /** How far behind the deadline. Negative: that much was left. */
    fun overrun(frame: Frame): Double
    fun judge(frame: Frame): Guilty
    /** Percentiles of the overrun, and who's guilty most often. */
    fun report(frames: List<Frame>): Report
}
