package com.androidaccelerator.p14.ch01.camera

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SurgeonTest {
    private val surgeon: Surgeon = TraceSurgeon()
    private fun main(name: String, start: Int, end: Int) = Slice(name, "main", start.toDouble(), end.toDouble())
    private fun state(state: State, start: Int, end: Int, thread: String = "main") = Stretch(thread, state, start.toDouble(), end.toDouble())
    private val budget = 16.0

    @Test fun `only frames that were too slow, the worst first`() {
        val trace = Trace(listOf(main("frame", 0, 10), main("frame", 16, 36), main("upload", 40, 900), main("frame", 1000, 1050)), emptyList())
        assertEquals(listOf(50.0, 20.0), surgeon.slowFrames(trace, budget).map { it.dur })
    }

    @Test fun `self time is the time without the children`() {
        val frame = main("frame", 0, 40)
        val trace = Trace(listOf(frame, main("compose", 2, 38), main("sort", 5, 25), main("text", 25, 30)), emptyList())
        assertEquals(
            listOf(Cost("sort", 1, 20.0), Cost("compose", 1, 11.0), Cost("text", 1, 5.0), Cost("frame", 1, 4.0)),
            surgeon.examine(trace, frame, budget).costs,
        )
    }

    @Test fun `the same name is added up`() {
        val frame = main("frame", 0, 30)
        val rows = List(5) { main("sort", 5 * it, 5 * it + 4) }
        assertEquals(Cost("sort", 5, 20.0), surgeon.examine(Trace(rows + frame, emptyList()), frame, budget).costs.first())
    }

    @Test fun `other threads and other frames have nothing to do with it`() {
        val frame = main("frame", 100, 120)
        val trace = Trace(listOf(main("sort", 0, 50), frame, main("text", 101, 103), Slice("decode", "worker", 100.0, 119.0)), emptyList())
        assertEquals(setOf("frame", "text"), surgeon.examine(trace, frame, budget).costs.map { it.name }.toSet())
    }

    @Test fun `states are cut at the borders of the frame`() {
        val frame = main("frame", 10, 40)
        val states = listOf(state(State.SLEEPING, 0, 15), state(State.RUNNING, 15, 100), state(State.RUNNING, 10, 40, "worker"))
        assertEquals(mapOf(State.SLEEPING to 5.0, State.RUNNING to 25.0), surgeon.examine(Trace(listOf(frame), states), frame, budget).timeIn)
    }

    @Test fun `running all the time means too much work`() {
        val frame = main("frame", 0, 30)
        assertEquals(Verdict.TOO_MUCH_WORK, surgeon.examine(Trace(listOf(frame), listOf(state(State.RUNNING, 0, 30))), frame, budget).verdict)
    }

    @Test fun `wants to run but nobody lets it`() {
        val frame = main("frame", 0, 30)
        val states = listOf(state(State.RUNNING, 0, 8), state(State.RUNNABLE, 8, 30))
        assertEquals(Verdict.NO_CORE_FREE, surgeon.examine(Trace(listOf(frame), states), frame, budget).verdict)
    }

    @Test fun `asleep means waiting for somebody, or for the disk`() {
        val frame = main("frame", 0, 30)
        fun verdict(s: State) = surgeon.examine(Trace(listOf(frame), listOf(state(State.RUNNING, 0, 5), state(s, 5, 30))), frame, budget).verdict
        assertEquals(Verdict.WAITS_FOR_SOMEBODY, verdict(State.SLEEPING))
        assertEquals(Verdict.WAITS_FOR_THE_DISK, verdict(State.DISK_SLEEP))
    }

    @Test fun `a frame that made it needs no doctor`() {
        val frame = main("frame", 0, 9)
        assertEquals(Verdict.FAST_ENOUGH, surgeon.examine(Trace(listOf(frame), listOf(state(State.RUNNABLE, 0, 9))), frame, budget).verdict)
    }
}
