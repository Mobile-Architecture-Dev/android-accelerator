package com.androidaccelerator.p03.ch04.minilooper

import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit

class FakeClock(var now: Long = 0) : Clock { override fun uptimeMillis() = now }

/** Runs [block] on a fresh thread, so `ThreadLocal` state never leaks between tests. */
fun onFreshThread(block: () -> Unit) {
    val task = FutureTask { block() }
    Thread(task, "test-looper").apply { isDaemon = true }.start()
    try {
        task.get(5, TimeUnit.SECONDS)
    } catch (e: ExecutionException) {
        throw e.cause ?: e
    }
}

/** Prepares a looper with a [FakeClock] on a fresh thread and hands both to [block]. */
fun withLooper(block: (looper: MiniLooper, clock: FakeClock) -> Unit) = onFreshThread {
    val clock = FakeClock()
    MiniLooper.prepare(clock)
    block(MiniLooper.myLooper()!!, clock)
}
