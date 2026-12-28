package com.androidaccelerator.p03.ch02

import android.os.Process
import java.io.File

object WhoAmI {
    /** The process that forked us. */
    fun parent(): Int = File("/proc/self/stat").readText().substringAfterLast(") ").split(" ")[1].toInt()

    fun report() = "pid ${Process.myPid()}, uid ${Process.myUid()}, parent ${parent()}"
}
