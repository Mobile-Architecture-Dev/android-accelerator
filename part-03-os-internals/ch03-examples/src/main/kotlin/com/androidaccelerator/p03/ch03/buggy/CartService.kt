package com.androidaccelerator.p03.ch03.buggy

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.androidaccelerator.p03.ch03.IBakery
import com.androidaccelerator.p03.ch03.IBakeryCallback

class CartService : Service() {
    private var total = 0
    private val callbacks = mutableListOf<IBakeryCallback>()

    private val binder = object : IBakery.Stub() {
        override fun order(cake: String, count: Int): Int {
            total += count
            return total
        }

        override fun orderLater(cake: String, callback: IBakeryCallback) {
            callbacks += callback
            callbacks.forEach { it.onReady(cake) }
        }
    }

    override fun onBind(intent: Intent): IBinder = binder
}
