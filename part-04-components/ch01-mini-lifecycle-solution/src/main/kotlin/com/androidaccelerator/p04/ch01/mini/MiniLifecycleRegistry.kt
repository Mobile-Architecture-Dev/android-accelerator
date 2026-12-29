package com.androidaccelerator.p04.ch01.mini

/** A small copy of AndroidX's LifecycleRegistry. Everything runs on one thread. */
class MiniLifecycleRegistry {
    var state = State.INITIALIZED
        private set

    private class Entry(val observer: Observer, var state: State = State.INITIALIZED)
    private val entries = mutableListOf<Entry>()
    private var syncing = false

    fun addObserver(observer: Observer) {
        if (state == State.DESTROYED || entries.any { it.observer === observer }) return
        entries += Entry(observer)
        sync()
    }

    fun removeObserver(observer: Observer) {
        entries.removeAll { it.observer === observer }
    }

    /** The activity calls this. */
    fun handle(event: Event) {
        state = event.to
        sync()
    }

    /** Takes one single step at a time, until everybody is where [state] is. */
    private fun sync() {
        if (syncing) return                                  // the loop below will see the change
        syncing = true
        try {
            while (true) if (!stepDown() && !stepUp()) return
        } finally { syncing = false }
    }

    private fun stepDown(): Boolean {
        val entry = entries.lastOrNull { it.state > state } ?: return false      // the newest first
        return entry.take(Event.downFrom(entry.state))
    }

    private fun stepUp(): Boolean {
        val entry = entries.firstOrNull { it.state < state } ?: return false     // the oldest first
        return entry.take(Event.upFrom(entry.state))
    }

    private fun Entry.take(event: Event?): Boolean {
        if (event == null) return false
        state = event.to                                     // first the note, then the call
        observer.onEvent(event)
        return true
    }
}
