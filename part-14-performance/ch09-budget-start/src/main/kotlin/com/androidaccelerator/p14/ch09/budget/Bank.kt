package com.androidaccelerator.p14.ch09.budget

/** One hour of real life. [bad] sessions are those with a crash, or a slow start: whatever you're counting. */
data class Hour(val sessions: Long, val bad: Long)

/** "99.8% of sessions in 28 days": [target] = 0.998, [windowHours] = 672. */
data class Goal(val target: Double, val windowHours: Int)

enum class Alarm { NONE, TICKET, PAGE }

/** Compared with the version before. */
enum class Rollout { WAIT, CONTINUE, STOP }

interface Bank {
    /** 1.0: nothing spent. 0.0: all gone. Below zero: overdrawn. Only the last [Goal.windowHours] count. */
    fun left(goal: Goal, history: List<Hour>): Double

    /** How fast are we spending? 1.0: exactly gone at the end of the window. Null without any sessions. */
    fun burnRate(goal: Goal, history: List<Hour>, lastHours: Int): Double?

    /** Loud if it burns brightly: 14.4 over 1 hour. Quiet if it smolders: 6 over 6 hours. Never for a handful of sessions. */
    fun alarm(goal: Goal, history: List<Hour>, minSessions: Long = 1_000): Alarm

    /** Is the new version worse than the old one, or is it only chance? */
    fun rollout(old: Hour, new: Hour, minSessions: Long = 5_000): Rollout
}
