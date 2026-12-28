package com.androidaccelerator.p03.ch04

import android.os.Handler
import android.os.Looper
import android.os.MessageQueue
import android.os.SystemClock

/** Runs [block] on the main thread at the first idle moment, or after [timeoutMs] at the latest. */
fun runWhenIdle(timeoutMs: Long = 5_000, block: () -> Unit) {
    val main = Handler(Looper.getMainLooper())
    val token = Any()
    var done = false                                         // only touched on the main thread
    val idler = MessageQueue.IdleHandler {
        main.removeCallbacksAndMessages(token)               // cancel the fallback
        if (!done) { done = true; block() }
        false                                                // 👈 one-shot
    }
    main.post {
        Looper.myQueue().addIdleHandler(idler)
        main.postAtTime({                                    // 👈 fallback for a never-idle thread
            Looper.myQueue().removeIdleHandler(idler)
            if (!done) { done = true; block() }
        }, token, SystemClock.uptimeMillis() + timeoutMs)
    }
}
