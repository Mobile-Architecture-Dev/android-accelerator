package com.androidaccelerator.p01.ch06.leaks

import android.app.Activity
import android.content.Context

// Things that live as long as the process.

object CurrentScreen {
    var activity: Activity? = null
}

object LocationFeed {
    private val listeners = mutableSetOf<() -> Unit>()
    fun add(listener: () -> Unit) { listeners += listener }
    fun remove(listener: () -> Unit) { listeners -= listener }
}

class Toaster private constructor(private val context: Context) {
    companion object {
        private var instance: Toaster? = null
        fun leakyGet(context: Context) = instance ?: Toaster(context).also { instance = it }
        fun get(context: Context) = instance ?: Toaster(context.applicationContext).also { instance = it }
        internal fun reset() { instance = null }
    }
}
