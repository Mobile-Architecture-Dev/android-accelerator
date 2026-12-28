package com.androidaccelerator.p03.ch04

import android.os.Looper

class SimpleHandlerThread(name: String) : Thread(name) {   // android.os.Looper imported
    private val lock = java.lang.Object()
    @Volatile private var looper: Looper? = null

    override fun run() {
        Looper.prepare()
        synchronized(lock) {
            looper = Looper.myLooper()
            lock.notifyAll()                           // 👈 release getLooper() callers
        }
        Looper.loop()                                  // returns after quit()/quitSafely()
    }
    fun getLooper(): Looper {
        synchronized(lock) {
            while (looper == null) {                   // 👈 guarded wait
                check(isAlive) { "Not started, or died before preparing" }
                lock.wait()
            }
            return looper!!
        }
    }

    fun quitSafely(): Boolean = looper?.let { it.quitSafely(); true } ?: false
}
