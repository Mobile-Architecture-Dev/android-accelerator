package com.androidaccelerator.p03.ch04.minilooper

class MiniLooper private constructor(val clock: Clock) {
    val queue = MiniMessageQueue(clock)

    /** Runs messages until the queue has quit. Blocks while nothing is due. */
    fun loop() { TODO() }

    /** Runs everything that's due now, then returns. Never blocks. */
    fun idle() { TODO() }

    fun quit() = queue.quit(safe = false)
    fun quitSafely() = queue.quit(safe = true)

    companion object {
        /** Creates the looper of the current thread. Throws if it already has one. */
        fun prepare(clock: Clock = Clock { System.nanoTime() / 1_000_000 }) { TODO() }

        fun myLooper(): MiniLooper? = TODO()
    }
}
