package com.androidaccelerator.p04.ch01

import android.util.Log
import java.util.concurrent.CopyOnWriteArrayList

/** Everything that the actors say, in order. The tests read it, and so can you: `adb logcat -s Script`. */
object Script {
    private val lines = CopyOnWriteArrayList<String>()
    fun note(line: String) { Log.i("Script", line); lines += line }
    fun clear() = lines.clear()
    fun read(): List<String> = lines.toList()
}
