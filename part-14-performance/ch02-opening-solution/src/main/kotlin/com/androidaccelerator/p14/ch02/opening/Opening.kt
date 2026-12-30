package com.androidaccelerator.p14.ch02.opening

enum class Stage { BEFORE_DOORS, AFTER_FIRST_FRAME, WHEN_IDLE }

/** One piece of work at the start. [needs] are names of tasks that must be done before it. */
data class Task(val name: String, val ms: Int, val stage: Stage, val mainThread: Boolean = false, val needs: List<String> = emptyList())

data class Slot(val task: String, val startMs: Int, val endMs: Int, val mainThread: Boolean)

/** [doorsOpenAt] is when the last task of the first stage is done. The first frame can't come earlier. */
data class Plan(val slots: List<Slot>, val doorsOpenAt: Int) { operator fun get(task: String) = slots.first { it.task == task } }

class BadPlan(message: String) : IllegalArgumentException(message)

interface Manager {
    /** One main thread, and [workers] threads in the background. */
    fun plan(tasks: List<Task>, workers: Int): Plan

    /** The chain that decides how long the first stage takes. More threads don't help against it. */
    fun criticalPath(tasks: List<Task>): List<String>
}
