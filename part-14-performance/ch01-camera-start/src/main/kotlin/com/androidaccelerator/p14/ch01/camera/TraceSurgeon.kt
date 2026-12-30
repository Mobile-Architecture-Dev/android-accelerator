package com.androidaccelerator.p14.ch01.camera

/** Sees that a frame was slow. And blames the CPU, always. */
class TraceSurgeon : Surgeon {
    override fun slowFrames(trace: Trace, budgetMs: Double) = trace.slices.filter { it.dur > budgetMs }

    override fun examine(trace: Trace, frame: Slice, budgetMs: Double): Finding {
        // TODO: clip the states to the frame, calculate self times, and give an honest verdict
        val costs = trace.slices.map { Cost(it.name, 1, it.dur) }
        return Finding(frame, mapOf(State.RUNNING to frame.dur), costs, Verdict.TOO_MUCH_WORK)
    }
}
