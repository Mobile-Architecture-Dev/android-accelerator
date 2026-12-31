package com.androidaccelerator.p17.ch03.fusebox

enum class Kind {
    /** Turns something new on. Must not change while somebody is using it. */
    RELEASE,
    /** Turns something broken off. Every minute counts. */
    KILL_SWITCH,
}

class Flag(val key: String, val default: Boolean, val kind: Kind)

/** Survives the end of the process. */
interface Disk {
    var values: Map<String, String>
    /** Starts in a row that didn't get as far as the first screen. */
    var failedStarts: Int
}

interface FuseBox {
    /** Right at the beginning of the process, before anybody asks for a flag. */
    fun startSession()
    /** The first screen is there. */
    fun startSucceeded()
    /** New values from the server. Can come at any time. Contains *all* values. */
    fun onFetched(values: Map<String, String>)
    operator fun get(flag: Flag): Boolean
}

const val MAX_FAILED_STARTS = 2
