package com.androidaccelerator.p03.ch04.minilooper

class MiniMessageQueue(private val clock: Clock) {
    /** Adds [msg] in `when` order. Returns false after quitting. */
    fun enqueue(msg: MiniMessage, whenMs: Long): Boolean = TODO()

    /** Blocks until a message is due. Returns null once quitting and nothing due is left. */
    fun next(): MiniMessage? = TODO()

    /** Never blocks: returns the head if it's due now, else null. Used by [MiniLooper.idle]. */
    fun pollDue(): MiniMessage? = TODO()

    /** [safe] = true keeps messages that are already due and drops the rest. */
    fun quit(safe: Boolean) { TODO() }
}
