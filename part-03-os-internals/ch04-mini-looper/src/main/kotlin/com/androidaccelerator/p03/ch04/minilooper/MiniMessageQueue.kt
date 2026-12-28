package com.androidaccelerator.p03.ch04.minilooper

import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class MiniMessageQueue(private val clock: Clock) {
    private val lock = ReentrantLock()
    private val headChanged = lock.newCondition()   // the "doorbell"
    private var head: MiniMessage? = null
    private var quitting = false

    fun enqueue(msg: MiniMessage, whenMs: Long): Boolean = lock.withLock {
        if (quitting) return false
        msg.whenMs = whenMs
        var prev: MiniMessage? = null
        var p = head
        while (p != null && p.whenMs <= whenMs) { prev = p; p = p.next }   // 👈 FIFO for ties
        msg.next = p
        if (prev == null) { head = msg; headChanged.signal() }            // 👈 wake only on a new head
        else prev.next = msg
        true
    }

    fun next(): MiniMessage? {
        lock.lock()
        try {
            while (true) {
                val now = clock.uptimeMillis()
                val msg = head
                if (msg != null && msg.whenMs <= now) return unlinkHead()
                if (quitting) return null
                if (msg == null) headChanged.await()                              // "epoll_wait(-1)"
                else headChanged.await(msg.whenMs - now, TimeUnit.MILLISECONDS)   // 👈 "epoll_wait(N)"
            }
        } finally {
            lock.unlock()
        }
    }

    fun pollDue(): MiniMessage? = lock.withLock {
        val msg = head
        if (msg != null && msg.whenMs <= clock.uptimeMillis()) unlinkHead() else null
    }

    fun quit(safe: Boolean) {
        lock.withLock {
            if (quitting) return
            quitting = true
            val now = clock.uptimeMillis()
            if (!safe || head.let { it == null || it.whenMs > now }) {
                head = null                                         // quit(): drop everything
            } else {
                var p = head!!
                while (true) { val n = p.next ?: break; if (n.whenMs > now) break; p = n }
                p.next = null                                       // quitSafely(): drop the future tail
            }
            headChanged.signalAll()                                 // 👈 wake a sleeping next()
        }
    }

    private fun unlinkHead(): MiniMessage { val m = head!!; head = m.next; m.next = null; return m }
}
