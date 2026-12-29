package com.androidaccelerator.p04.ch01.mini

/** A small copy of AndroidX's LifecycleRegistry. Everything runs on one thread. */
class MiniLifecycleRegistry {
    var state = State.INITIALIZED
        private set

    private class Entry(val observer: Observer, var state: State = State.INITIALIZED)
    private val entries = mutableListOf<Entry>()

    fun addObserver(observer: Observer) {
        // TODO Part B: a late observer has to catch up, one step at a time.
        entries += Entry(observer)
    }

    fun removeObserver(observer: Observer) {
        entries.removeAll { it.observer === observer }
    }

    /** The activity calls this. */
    fun handle(event: Event) {
        state = event.to
        // TODO Part A: move each observer to the new state, without skipping a step.
        // TODO Part C: on the way down, the newest observer goes first.
        // TODO Part D: an observer may add or remove observers, or cause the next event, while you're in here.
        entries.forEach { it.observer.onEvent(event) }
    }
}
