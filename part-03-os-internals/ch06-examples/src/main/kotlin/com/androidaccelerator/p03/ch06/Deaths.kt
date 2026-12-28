package com.androidaccelerator.p03.ch06

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.ApplicationExitInfo.*
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi

fun lastDeaths(context: Context): List<String> {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
    return context.getSystemService(ActivityManager::class.java)
        .getHistoricalProcessExitReasons(null, 0, 5)       // my package, any process, the last five
        .map { "${it.processName}: ${it.reasonName()}, importance ${it.importance}, ${it.description}" }
}

@RequiresApi(Build.VERSION_CODES.R)
fun ApplicationExitInfo.reasonName(): String = when (reason) {
    REASON_LOW_MEMORY -> "the system needed the memory"
    REASON_CRASH -> "exception"
    REASON_CRASH_NATIVE -> "native crash"
    REASON_ANR -> "ANR"
    REASON_USER_REQUESTED -> "the user, or adb"
    REASON_EXIT_SELF -> "exit($status)"
    REASON_SIGNALED -> "signal $status"
    else -> "reason $reason"
}
