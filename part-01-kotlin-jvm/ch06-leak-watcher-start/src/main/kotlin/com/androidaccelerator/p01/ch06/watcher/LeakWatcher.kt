package com.androidaccelerator.p01.ch06.watcher

/**
 * Tells you which closed screens are still in memory.
 * This version has a funny bug: it reports every screen. Can you see why?
 */
class LeakWatcher {
    private val watched = mutableMapOf<Any, String>()

    /** Call this when [closed] has done its job and should be collected soon. */
    fun watch(closed: Any, name: String) {
        watched[closed] = name
    }

    /** The names of the watched objects that are still in memory after a GC. */
    fun retained(): List<String> {
        System.gc()
        return watched.values.toList()
    }
}
