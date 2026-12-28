package com.androidaccelerator.p03.ch06.coroner

import android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE

/** What we need from ApplicationExitInfo. A class of our own, so that the logic can be tested without a device. */
data class Death(val time: Long, val reason: Int, val status: Int = 0, val importance: Int = 400, val description: String = "") {
    val userWasLooking get() = importance <= IMPORTANCE_VISIBLE
}

enum class Verdict { OUR_BUG, TOO_MUCH_MEMORY, SYSTEM_NEEDED_ROOM, USER, UPDATE, OTHER }

fun Death.verdict(): Verdict = TODO("Step 1: which reasons belong together?")
