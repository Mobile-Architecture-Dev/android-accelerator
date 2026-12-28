package com.androidaccelerator.p03.ch03.fixed

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteCallbackList
import android.os.RemoteException
import com.androidaccelerator.p03.ch03.IBakery
import com.androidaccelerator.p03.ch03.IBakeryCallback
import java.util.concurrent.atomic.AtomicInteger

class CartService : Service() {
    private val total = AtomicInteger()
    private val callbacks = RemoteCallbackList<IBakeryCallback>()

    private val binder = object : IBakery.Stub() {
        override fun order(cake: String, count: Int): Int = total.addAndGet(count)

        override fun orderLater(cake: String, callback: IBakeryCallback) {
            callbacks.register(callback)
            synchronized(callbacks) {                    // one broadcast at a time
                repeat(callbacks.beginBroadcast()) { i ->
                    try { callbacks.getBroadcastItem(i).onReady(cake) } catch (e: RemoteException) { /* it's gone */ }
                }
                callbacks.finishBroadcast()
            }
        }
    }

    override fun onBind(intent: Intent): IBinder = binder
    override fun onDestroy() = callbacks.kill()
}
