package com.androidaccelerator.p11.ch05.treasurer

import java.time.LocalDate
import kotlin.time.Duration

/** Runs in CI. An empty list means that the build may go on. */
class Treasurer(private val budget: Budget) {

    fun check(entries: List<Entry>, today: LocalDate): List<Finding> =
        entries.flatMap { checkOne(it, today) } + checkTogether(entries)

    private fun checkOne(entry: Entry, today: LocalDate): List<Finding> = buildList {
        if (entry.team.isBlank()) add(Finding(Rule.NO_TEAM, entry.name))
        if (entry.userBenefit.isBlank()) add(Finding(Rule.NO_BENEFIT, entry.name))

        val exception = entry.allowedUntil
        if (exception != null && today > exception) add(Finding(Rule.EXCEPTION_OVER, entry.name))
        // An exception that still counts protects only from this one rule.
        if (exception == null && entry.every < budget.shortestInterval) add(Finding(Rule.TOO_OFTEN, entry.name))
    }

    private fun checkTogether(entries: List<Entry>): List<Finding> = buildList {
        val paid = entries.filterNot { it.whileCharging }
        if (paid.total() > budget.perDay) add(Finding(Rule.OVER_BUDGET, "app"))

        paid.groupBy { it.team }
            .filterValues { it.total() > budget.perDay * budget.teamShare }
            .keys.sorted()
            .forEach { add(Finding(Rule.TEAM_OVER_SHARE, it)) }

        val wakeUps = paid.filter { it.usesNetwork }.sumOf { it.runsPerDay }
        if (wakeUps > budget.networkWakeUps) add(Finding(Rule.TOO_MANY_WAKE_UPS, "app"))
    }

    private fun List<Entry>.total(): Duration = fold(Duration.ZERO) { sum, entry -> sum + entry.perDay }
}
