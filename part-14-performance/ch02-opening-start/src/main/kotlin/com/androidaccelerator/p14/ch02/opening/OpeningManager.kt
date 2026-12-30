package com.androidaccelerator.p14.ch02.opening

/** Does everything itself, one after the other, before the doors open. */
class OpeningManager : Manager {
    override fun plan(tasks: List<Task>, workers: Int): Plan {
        var now = 0
        val slots = tasks.map { Slot(it.name, now, now + it.ms, mainThread = true).also { slot -> now = slot.endMs } }
        return Plan(slots, now) // TODO: stages, dependencies, and helpers
    }

    override fun criticalPath(tasks: List<Task>): List<String> = tasks.map { it.name } // TODO
}
