package com.androidaccelerator.p02.ch03.mini

import java.util.PriorityQueue

/** A tiny Looper. Its clock jumps to the next task, so nothing really waits. */
class EventLoop {
    private class Task(val time: Long, val order: Int, val action: () -> Unit)

    private val queue = PriorityQueue(compareBy<Task>({ it.time }, { it.order }))
    private var posted = 0

    var now = 0L
        private set

    fun post(delayMillis: Long = 0, action: () -> Unit) {
        queue += Task(now + delayMillis, posted++, action)
    }

    /** Runs all tasks, one after the other, until the queue is empty. */
    fun run() {
        while (true) {
            val task = queue.poll() ?: return
            now = task.time
            task.action()
        }
    }
}
