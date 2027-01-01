package com.androidaccelerator.p18.ch05.diary

/** One line of a stack trace, already readable. */
data class Frame(val className: String)

data class Crash(val type: String, val message: String, val frames: List<Frame>)

/** What we send home. There's nothing in it about the app or the person. */
data class Entry(val type: String, val frames: List<String>, val sdkVersion: String, val count: Int)

/** The other handler: the one of the app, or of its crash tool. */
fun interface Handler { fun handle(crash: Crash) }

interface Diary {
    /** Called when the app crashes. Must always pass the crash on. */
    fun onCrash(crash: Crash)
    fun consent(given: Boolean)
    /** At most [max] entries, then the diary is empty. */
    fun takeEntries(max: Int): List<Entry>
}
