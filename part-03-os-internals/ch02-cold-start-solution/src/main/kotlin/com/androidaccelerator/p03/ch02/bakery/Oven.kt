package com.androidaccelerator.p03.ch02.bakery

import android.os.Looper
import android.os.Trace
import java.util.concurrent.CopyOnWriteArrayList

/** Stands for real work, such as reading files or starting an SDK. Don't change the times. */
object Oven {
    /** What has been done so far, and if it kept the main thread busy. */
    val done = CopyOnWriteArrayList<Pair<String, Boolean>>()

    fun bake(name: String, ms: Long) {
        Trace.beginSection(name)
        val end = System.nanoTime() + ms * 1_000_000
        while (System.nanoTime() < end) Math.sqrt(ms.toDouble())
        done += name to (Looper.myLooper() == Looper.getMainLooper())
        Trace.endSection()
    }
}
