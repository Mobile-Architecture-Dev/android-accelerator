package com.androidaccelerator.p01.ch06.leaks

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import kotlin.concurrent.thread

class StaticFieldActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        CurrentScreen.activity = this                     // leak 1: a static field
    }
}

class ListenerActivity : Activity() {
    override fun onStart() {
        super.onStart()
        LocationFeed.add { title = "Moved" }              // leak 2: never removed
    }
}

class SingletonContextActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        Toaster.leakyGet(this)                            // leak 3: a singleton keeps the context
    }
}

class DelayedMessageActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        Handler(Looper.getMainLooper())
            .postDelayed({ title = "Offer!" }, 600_000)   // leak 4: waits 10 minutes in the queue
    }
}

class ThreadActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        thread(isDaemon = true) {
            while (true) { Thread.sleep(1000); runOnUiThread { title = "Tick" } }   // leak 5
        }
    }
}
