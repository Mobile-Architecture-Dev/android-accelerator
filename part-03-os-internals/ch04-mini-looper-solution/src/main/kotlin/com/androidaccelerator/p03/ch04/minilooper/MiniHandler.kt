package com.androidaccelerator.p03.ch04.minilooper

fun interface Clock { fun uptimeMillis(): Long }

class MiniMessage(val target: MiniHandler, val callback: Runnable) {
    internal var whenMs: Long = 0
    internal var next: MiniMessage? = null          // singly linked list, like AOSP
}

class MiniHandler(private val looper: MiniLooper) {
    fun post(r: Runnable): Boolean = postDelayed(r, 0)
    fun postDelayed(r: Runnable, delayMs: Long): Boolean =
        looper.queue.enqueue(MiniMessage(this, r), looper.clock.uptimeMillis() + delayMs)
}
