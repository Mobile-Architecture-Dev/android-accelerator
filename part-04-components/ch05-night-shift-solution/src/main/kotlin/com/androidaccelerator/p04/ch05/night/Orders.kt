package com.androidaccelerator.p04.ch05.night

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

class MainActivity : Activity()

/** Imagine a database. Writing takes a moment, and an order without a number is an error. */
object Orders {
    val saved = CopyOnWriteArrayList<String>()
    fun save(id: String?) {
        Thread.sleep(400)
        saved += requireNotNull(id) { "An order needs a number" }
    }
}

/** The kitchen sends a broadcast for each order. */
class OrderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()                 // "I'm not done yet." The system keeps the process.
        thread {
            try {
                Orders.save(intent.getStringExtra("id"))
            } catch (e: IllegalArgumentException) {
                android.util.Log.w("NightShift", "Order refused", e)
            } finally {
                pending.finish()                // always, or it's an ANR
            }
        }
    }
}
