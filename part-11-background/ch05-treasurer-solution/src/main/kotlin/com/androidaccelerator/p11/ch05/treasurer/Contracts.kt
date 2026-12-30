package com.androidaccelerator.p11.ch05.treasurer

import java.time.LocalDate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/** One line in the list of background work. Every team must add its jobs here. */
data class Entry(
    val name: String,
    val team: String,
    /** What the user loses when this job is gone. */
    val userBenefit: String,
    val every: Duration,
    val runsFor: Duration,
    val usesNetwork: Boolean = false,
    /** Only runs while the phone is charging, so it costs no battery. */
    val whileCharging: Boolean = false,
    /** An exception that was allowed for some time. */
    val allowedUntil: LocalDate? = null,
) {
    val runsPerDay: Double get() = 1.days / every
    val perDay: Duration get() = runsFor * runsPerDay
}

data class Budget(
    val shortestInterval: Duration,
    /** Job time per day away from the charger, for the whole app. */
    val perDay: Duration,
    /** The largest part of that time for one team. 0.5 is one half. */
    val teamShare: Double,
    /** How many times a day the app may wake up the radio. */
    val networkWakeUps: Int,
)

data class Finding(val rule: Rule, val who: String)

enum class Rule { NO_TEAM, NO_BENEFIT, TOO_OFTEN, EXCEPTION_OVER, OVER_BUDGET, TEAM_OVER_SHARE, TOO_MANY_WAKE_UPS }
