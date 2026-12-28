package com.androidaccelerator.p03.ch03

import android.app.Application
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.SharedMemory
import java.util.Collections

object Singleton { var counter = 0; var applications = 0 }

class CountingApplication : Application() {
    override fun onCreate() { super.onCreate(); Singleton.applications++ }
}

open class ProbeService : Service() {
    private val received = Collections.synchronizedList(mutableListOf<Int>())
    private val binder = object : IProbe.Stub() {
        override fun pid() = Process.myPid()
        override fun callingPid() = Binder.getCallingPid()
        override fun callingUid() = Binder.getCallingUid()
        override fun thread(): String = Thread.currentThread().name
        override fun sleep(ms: Long) = Thread.sleep(ms)
        override fun size(data: ByteArray) = data.size
        override fun keep(data: ByteArray, ms: Long): Int { Thread.sleep(ms); return data.size }
        override fun make(size: Int) = ByteArray(size)
        override fun sizeOf(memory: SharedMemory) = memory.use { it.size }
        override fun fail(kind: Int) { when (kind) {
            0 -> throw IllegalStateException("closed on Mondays")
            1 -> throw SecurityException("no entry")
            else -> throw ArithmeticException("not a parcelable exception")
        } }
        override fun stockOf(cake: String): Int = if (cake == "plum") 7 else throw NoSuchElementException(cake)
        override fun note(number: Int, ms: Long) { Thread.sleep(ms); received += number }
        override fun notes() = synchronized(received) { received.toIntArray().also { received.clear() } }
        override fun counter() = ++Singleton.counter
        override fun applicationsCreated() = Singleton.applications
        override fun die() = Process.killProcess(Process.myPid())
    }
    override fun onBind(intent: Intent): IBinder = binder
}

class LocalProbeService : ProbeService()

/** The Messenger way: everything on one Looper thread, one after the other. */
class LoopService : Service() {
    private val thread = HandlerThread("orders").apply { start() }
    private val messenger by lazy { Messenger(object : Handler(thread.looper) {
        override fun handleMessage(msg: Message) {
            msg.replyTo.send(Message.obtain(null, msg.what).apply { data.putString("thread", Thread.currentThread().name) })
        }
    }) }
    override fun onBind(intent: Intent): IBinder = messenger.binder
}
