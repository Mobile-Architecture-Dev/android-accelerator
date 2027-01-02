package com.androidaccelerator.p22.ch06.gauntlet.pr02

import android.content.Context
import android.util.Log

/**
 * PR 2: "One tracker for the whole app. Each screen calls `Tracker.get(this)`."
 */
class Tracker private constructor(val context: Context) {
    fun screen(name: String) = Log.d("Tracker", "${context.packageName}: $name")

    companion object {
        private var instance: Tracker? = null
        fun get(context: Context): Tracker = instance ?: Tracker(context.applicationContext).also { instance = it } // 👈
    }
}
