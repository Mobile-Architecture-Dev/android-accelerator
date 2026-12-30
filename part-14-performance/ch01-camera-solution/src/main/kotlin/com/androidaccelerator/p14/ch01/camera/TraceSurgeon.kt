package com.androidaccelerator.p14.ch01.camera

import kotlin.math.max
import kotlin.math.min

class TraceSurgeon : Surgeon {
    override fun slowFrames(trace: Trace, budgetMs: Double) =
        trace.slices.filter { it.name == "frame" && it.dur > budgetMs }.sortedByDescending { it.dur }

    override fun examine(trace: Trace, frame: Slice, budgetMs: Double): Finding {
        val timeIn = timeInStates(trace, frame)
        return Finding(frame, timeIn, costs(trace, frame), verdict(frame, timeIn, budgetMs))
    }

    private fun timeInStates(trace: Trace, frame: Slice): Map<State, Double> = trace.states
        .filter { it.thread == frame.thread }
        .groupBy { it.state }
        .mapValues { (_, parts) -> parts.sumOf { max(0.0, min(it.end, frame.end) - max(it.start, frame.start)) } }
        .filterValues { it > 0 }

    /** Self time: my time, minus the time of my direct children. */
    private fun costs(trace: Trace, frame: Slice): List<Cost> {
        val self = LinkedHashMap<Slice, Double>()
        val open = ArrayDeque<Slice>()
        val inside = trace.slices.filter { it.thread == frame.thread && it.start >= frame.start && it.end <= frame.end }
        for (slice in inside.sortedWith(compareBy({ it.start }, { -it.dur }))) {
            while (open.isNotEmpty() && open.last().end <= slice.start) open.removeLast()
            open.lastOrNull()?.let { parent -> self[parent] = self.getValue(parent) - slice.dur }
            self[slice] = slice.dur
            open.addLast(slice)
        }
        return self.entries.groupBy { it.key.name }
            .map { (name, all) -> Cost(name, all.size, all.sumOf { it.value }) }
            .sortedByDescending { it.selfMs }
    }

    private fun verdict(frame: Slice, timeIn: Map<State, Double>, budgetMs: Double): Verdict {
        if (frame.dur <= budgetMs) return Verdict.FAST_ENOUGH
        return when (timeIn.maxByOrNull { it.value }?.key) {
            State.RUNNABLE -> Verdict.NO_CORE_FREE
            State.SLEEPING -> Verdict.WAITS_FOR_SOMEBODY
            State.DISK_SLEEP -> Verdict.WAITS_FOR_THE_DISK
            else -> Verdict.TOO_MUCH_WORK
        }
    }
}
