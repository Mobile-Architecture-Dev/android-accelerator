package com.androidaccelerator.p11.ch01

import android.content.Context
import android.os.PowerManager

/** The lock has a name you can find in reports, a time limit, and a finally. */
inline fun <T> Context.keepCpuAwake(name: String, maxMillis: Long, block: () -> T): T {
    val lock = getSystemService(PowerManager::class.java)
        .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:$name")
    lock.acquire(maxMillis)
    try {
        return block()
    } finally {
        if (lock.isHeld) lock.release()
    }
}
