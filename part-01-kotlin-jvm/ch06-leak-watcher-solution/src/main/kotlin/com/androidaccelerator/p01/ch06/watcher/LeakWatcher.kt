package com.androidaccelerator.p01.ch06.watcher

import java.lang.ref.ReferenceQueue
import java.lang.ref.WeakReference

class LeakWatcher {
    private class Ticket(closed: Any, val name: String, queue: ReferenceQueue<Any>) :
        WeakReference<Any>(closed, queue)

    private val queue = ReferenceQueue<Any>()
    private val open = mutableSetOf<Ticket>()     // strong references to the tickets, not to the screens

    /** Call this when [closed] has done its job and should be collected soon. */
    @Synchronized
    fun watch(closed: Any, name: String) {
        dropCollected()
        open += Ticket(closed, name, queue)
    }

    /** The names of the watched objects that are still in memory after a GC. */
    @Synchronized
    fun retained(): List<String> {
        dropCollected()
        if (open.isNotEmpty()) {
            Runtime.getRuntime().gc()
            Thread.sleep(100)                     // the queue is filled a moment after the GC
            dropCollected()
        }
        return open.map { it.name }
    }

    private fun dropCollected() {
        while (true) open -= (queue.poll() ?: return) as Ticket
    }
}
