package com.androidaccelerator.p03.ch06.coroner

import android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE
import android.app.ApplicationExitInfo.*

/** What we need from ApplicationExitInfo. A class of our own, so that the logic can be tested without a device. */
data class Death(val time: Long, val reason: Int, val status: Int = 0, val importance: Int = 400, val description: String = "") {
    val userWasLooking get() = importance <= IMPORTANCE_VISIBLE
}

enum class Verdict { OUR_BUG, TOO_MUCH_MEMORY, SYSTEM_NEEDED_ROOM, USER, UPDATE, OTHER }

fun Death.verdict(): Verdict = when (reason) {
    REASON_CRASH, REASON_CRASH_NATIVE, REASON_ANR, REASON_INITIALIZATION_FAILURE -> Verdict.OUR_BUG
    REASON_EXCESSIVE_RESOURCE_USAGE, REASON_MEMORY_LIMITER -> Verdict.TOO_MUCH_MEMORY
    REASON_LOW_MEMORY -> Verdict.SYSTEM_NEEDED_ROOM
    REASON_SIGNALED -> if (status == SIGKILL) Verdict.SYSTEM_NEEDED_ROOM else Verdict.OTHER   // some devices can't say it better
    REASON_USER_REQUESTED, REASON_USER_STOPPED -> Verdict.USER
    REASON_PACKAGE_UPDATED, REASON_PACKAGE_STATE_CHANGE -> Verdict.UPDATE
    // Android 17.0 and 17 QPR1 only say it in the description
    REASON_OTHER -> if ("MemoryLimiter" in description) Verdict.TOO_MUCH_MEMORY else Verdict.OTHER
    else -> Verdict.OTHER
}

private const val SIGKILL = 9
private const val REASON_MEMORY_LIMITER = 17        // since Android 17 QPR2
