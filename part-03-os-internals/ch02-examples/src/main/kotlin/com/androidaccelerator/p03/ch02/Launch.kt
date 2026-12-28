package com.androidaccelerator.p03.ch02

import android.util.Log
import java.util.Collections

/** Notes each step of a launch, in the order in which it happens. */
object Launch {
    val steps: MutableList<String> = Collections.synchronizedList(mutableListOf())

    fun step(name: String) {
        steps += name
        Log.i("Launch", "$name on ${Thread.currentThread().name}")
    }
}
