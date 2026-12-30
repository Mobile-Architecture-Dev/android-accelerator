package com.androidaccelerator.p13.ch03.robot

/** A phone made of paper. It has a clock, a main thread with a queue, and threads in the background. */
class PaperPhone {
    private class Message(val dueMs: Long, val run: () -> Unit)
    private val queue = mutableListOf<Message>()
    private val background = mutableListOf<Message>()

    var nowMs = 0L
        private set

    /** Runs on the main thread, as soon as it's due. */
    fun post(delayMs: Long = 0, run: () -> Unit) { queue += Message(nowMs + delayMs, run) }

    /** Something slow on another thread. The main queue knows nothing about it. */
    fun inBackground(workMs: Long, done: () -> Unit) { background += Message(nowMs + workMs, done) }

    /** When's the next message on the main thread due? Null if there's none. */
    val nextDueMs: Long? get() = queue.minOfOrNull { it.dueMs }

    /** One millisecond of life: first the main thread, then the background. */
    fun live() {
        while (true) queue.filter { it.dueMs <= nowMs }.minByOrNull { it.dueMs }?.let { queue -= it; it.run() } ?: break
        background.filter { it.dueMs <= nowMs }.forEach { background -= it; it.run() }
        nowMs++
    }
}
