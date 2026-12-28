package com.androidaccelerator.p03.ch04.minilooper

class MiniLooper private constructor(val clock: Clock) {
    val queue = MiniMessageQueue(clock)

    fun loop() { while (true) { val msg = queue.next() ?: return; msg.callback.run() } }
    fun idle() { while (true) { val msg = queue.pollDue() ?: return; msg.callback.run() } }
    fun quit() = queue.quit(safe = false)
    fun quitSafely() = queue.quit(safe = true)

    companion object {
        private val current = ThreadLocal<MiniLooper?>()
        fun prepare(clock: Clock = Clock { System.nanoTime() / 1_000_000 }) {
            check(current.get() == null) { "Only one MiniLooper may be created per thread" }
            current.set(MiniLooper(clock))
        }
        fun myLooper(): MiniLooper? = current.get()
    }
}
