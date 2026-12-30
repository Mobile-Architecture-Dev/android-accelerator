package com.androidaccelerator.p14.ch09.budget

import kotlin.math.sqrt

class ErrorBudgetBank : Bank {
    override fun left(goal: Goal, history: List<Hour>): Double {
        val window = history.takeLast(goal.windowHours)
        val allowed = window.sumOf { it.sessions } * (1 - goal.target)
        return if (allowed == 0.0) 1.0 else 1 - window.sumOf { it.bad } / allowed
    }

    override fun burnRate(goal: Goal, history: List<Hour>, lastHours: Int): Double? {
        val part = history.takeLast(lastHours)
        val sessions = part.sumOf { it.sessions }
        if (sessions == 0L) return null
        return part.sumOf { it.bad }.toDouble() / sessions / (1 - goal.target)
    }

    override fun alarm(goal: Goal, history: List<Hour>, minSessions: Long): Alarm {
        fun burns(hours: Int, limit: Double): Boolean {
            if (history.takeLast(hours).sumOf { it.sessions } < minSessions) return false
            return burnRate(goal, history, hours)!! >= limit
        }
        return when {
            burns(hours = 1, limit = 14.4) -> Alarm.PAGE
            // Six hours for the decision, and the last hour to see if it's still going on.
            burns(hours = 6, limit = 6.0) && (burnRate(goal, history, 1) ?: 0.0) >= 6.0 -> Alarm.TICKET
            else -> Alarm.NONE
        }
    }

    override fun rollout(old: Hour, new: Hour, minSessions: Long): Rollout {
        if (new.sessions < minSessions || old.sessions < minSessions) return Rollout.WAIT
        val before = old.bad.toDouble() / old.sessions
        val now = new.bad.toDouble() / new.sessions
        val both = (old.bad + new.bad).toDouble() / (old.sessions + new.sessions)
        val noise = sqrt(both * (1 - both) * (1.0 / old.sessions + 1.0 / new.sessions))
        // Three times the noise: chance is hardly an explanation. And at least 10% worse: small things aren't worth a stop.
        return if (now - before > 3 * noise && now > before * 1.1) Rollout.STOP else Rollout.CONTINUE
    }
}
