package com.androidaccelerator.p01.ch06.leaks

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import kotlin.concurrent.thread

class FixedListenerActivity : Activity() {
    private val onMoved: () -> Unit = { title = "Moved" }

    override fun onStart() { super.onStart(); LocationFeed.add(onMoved) }
    override fun onStop() { LocationFeed.remove(onMoved); super.onStop() }
}

class FixedSingletonContextActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        Toaster.get(this)                       // keeps the application context instead
    }
}

class FixedDelayedMessageActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        handler.postDelayed({ title = "Offer!" }, 600_000)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)     // everything this handler has posted
        super.onDestroy()
    }
}

class FixedThreadActivity : Activity() {
    private lateinit var ticker: Thread

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        ticker = thread(isDaemon = true) {
            try {
                while (true) { Thread.sleep(1000); runOnUiThread { title = "Tick" } }
            } catch (_: InterruptedException) { }     // the screen is closed: stop
        }
    }

    override fun onDestroy() { ticker.interrupt(); super.onDestroy() }
}
