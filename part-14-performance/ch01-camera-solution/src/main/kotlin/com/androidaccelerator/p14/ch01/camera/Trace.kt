package com.androidaccelerator.p14.ch01.camera

/** What a thread was doing. The letters are the ones that Perfetto shows. */
enum class State { RUNNING, RUNNABLE, SLEEPING, DISK_SLEEP }

/** A named piece of work on one thread. Times in milliseconds. */
data class Slice(val name: String, val thread: String, val start: Double, val end: Double) { val dur get() = end - start }

/** The thread was in this state. The parts of a thread never overlap. */
data class Stretch(val thread: String, val state: State, val start: Double, val end: Double)

data class Trace(val slices: List<Slice>, val states: List<Stretch>)

/** One line of the annotation: the name, how often, and the time without the slices inside it. */
data class Cost(val name: String, val count: Int, val selfMs: Double)

enum class Verdict { FAST_ENOUGH, TOO_MUCH_WORK, NO_CORE_FREE, WAITS_FOR_SOMEBODY, WAITS_FOR_THE_DISK }

/** What you find out about one slow frame. */
data class Finding(val frame: Slice, val timeIn: Map<State, Double>, val costs: List<Cost>, val verdict: Verdict)

interface Surgeon {
    /** All slices called "frame" that took longer than [budgetMs], the worst first. */
    fun slowFrames(trace: Trace, budgetMs: Double): List<Slice>

    /** Looks at one frame, only on its own thread, and only between its start and its end. */
    fun examine(trace: Trace, frame: Slice, budgetMs: Double): Finding
}
