package com.androidaccelerator.p09.ch02.keeper

import android.os.Bundle
import android.widget.Button

class CounterKeeper : Keepable() {
    var count = 0
    var isCleared = false
        private set
    override fun onCleared() { isCleared = true }
}

/** Tap a few times, and rotate the phone. */
class MainActivity : KeeperActivity() {
    val counter by lazy { store.getOrCreate("counter") { CounterKeeper() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val button = Button(this)
        fun show() { button.text = "Counted ${counter.count}\nActivity ${System.identityHashCode(this)}\nKeeper ${System.identityHashCode(counter)}" }
        button.setOnClickListener { counter.count++; show() }
        show()
        setContentView(button)
    }
}

/** Has a store, but doesn't use it. That's where one of the bugs is waiting. */
class QuietActivity : KeeperActivity()
