package com.androidaccelerator.p03.ch03

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit.SECONDS

val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

fun <R> bound(service: Class<out Service>, block: (IBinder) -> R): R {
    val binder = CompletableFuture<IBinder>()
    val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) { binder.complete(service) }
        override fun onServiceDisconnected(name: ComponentName) = Unit
    }
    check(context.bindService(Intent(context, service), connection, Context.BIND_AUTO_CREATE))
    try { return block(binder.get(10, SECONDS)) } finally { context.unbindService(connection) }
}

fun <R> remote(block: (IProbe) -> R): R = bound(ProbeService::class.java) { block(IProbe.Stub.asInterface(it)) }

fun say(text: String) = android.util.Log.i("CLAIM", text)
