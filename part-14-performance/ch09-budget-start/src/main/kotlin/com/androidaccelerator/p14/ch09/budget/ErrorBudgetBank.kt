package com.androidaccelerator.p14.ch09.budget

/** Looks at the last hour, and panics. */
class ErrorBudgetBank : Bank {
    override fun left(goal: Goal, history: List<Hour>) = 1.0 // TODO
    override fun burnRate(goal: Goal, history: List<Hour>, lastHours: Int): Double? =
        history.last().let { it.bad.toDouble() / it.sessions } // TODO: compared with what's allowed
    override fun alarm(goal: Goal, history: List<Hour>, minSessions: Long) =
        if (history.last().bad > 0) Alarm.PAGE else Alarm.NONE // TODO: the phone rings all night
    override fun rollout(old: Hour, new: Hour, minSessions: Long) =
        if (new.bad > old.bad) Rollout.STOP else Rollout.CONTINUE // TODO: could be chance
}
