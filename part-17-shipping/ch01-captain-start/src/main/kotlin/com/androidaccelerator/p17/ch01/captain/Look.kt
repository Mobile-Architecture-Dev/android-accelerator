package com.androidaccelerator.p17.ch01.captain

data class Health(val sessions: Int, val crashed: Int) {
    val crashRate get() = if (sessions == 0) 0.0 else crashed.toDouble() / sessions
}

/** What the captain sees on the dashboard. [old] is the previous version, in the same hours. */
data class Look(
    val percent: Int,
    val hoursAtThisStep: Int,
    val new: Health,
    val old: Health,
    /** Somebody has pressed the red button: wrong amounts, lost data. */
    val blocker: String? = null,
    val halted: Boolean = false,
)

sealed interface Order {
    data class Raise(val toPercent: Int) : Order
    data class Wait(val why: String) : Order
    data class Halt(val why: String) : Order
    data object Done : Order
}

val STEPS = listOf(1, 5, 20, 50, 100)
const val MIN_SESSIONS = 2_000
const val MIN_HOURS = 24

fun interface Captain { fun decide(look: Look): Order }
