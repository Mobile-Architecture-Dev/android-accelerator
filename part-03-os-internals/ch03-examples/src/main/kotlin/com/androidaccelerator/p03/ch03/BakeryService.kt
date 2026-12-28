package com.androidaccelerator.p03.ch03

import android.app.Service
import android.content.Intent
import android.os.IBinder
import java.util.concurrent.atomic.AtomicInteger

class BakeryService : Service() {
    private val sold = AtomicInteger()          // several Binder threads at the same time

    private val binder = object : IBakery.Stub() {
        override fun order(cake: String, count: Int): Int = sold.addAndGet(count)

        override fun orderLater(cake: String, callback: IBakeryCallback) {
            sold.incrementAndGet()
            callback.onReady(cake)
        }
    }

    override fun onBind(intent: Intent): IBinder = binder
}
