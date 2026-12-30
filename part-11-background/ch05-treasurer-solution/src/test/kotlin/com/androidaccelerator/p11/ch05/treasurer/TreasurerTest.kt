package com.androidaccelerator.p11.ch05.treasurer

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class TreasurerTest {
    private val today = LocalDate.of(2026, 12, 30)
    private val treasurer = Treasurer(
        Budget(shortestInterval = 1.hours, perDay = 20.minutes, teamShare = 0.5, networkWakeUps = 30),
    )

    private val sync = Entry(
        name = "sync", team = "core", userBenefit = "New plants show up on all devices",
        every = 6.hours, runsFor = 1.minutes, usesNetwork = true,
    )

    private fun check(vararg entries: Entry) = treasurer.check(entries.toList(), today)

    @Test fun `1 - a modest job is fine`() = assertEquals(emptyList(), check(sync))

    @Test fun `2 - a job without a team or a reason is not`() = assertEquals(
        listOf(Finding(Rule.NO_TEAM, "mystery"), Finding(Rule.NO_BENEFIT, "mystery")),
        check(sync.copy(name = "mystery", team = " ", userBenefit = "")),
    )

    @Test fun `3 - twice an hour is too often`() = assertEquals(
        listOf(Finding(Rule.TOO_OFTEN, "ping")),
        check(sync.copy(name = "ping", every = 30.minutes, runsFor = 0.1.minutes, usesNetwork = false)),
    )

    @Test fun `4 - an exception helps until its last day`() {
        val ping = sync.copy(name = "ping", every = 30.minutes, runsFor = 0.1.minutes, usesNetwork = false)
        assertEquals(emptyList(), check(ping.copy(allowedUntil = today)))
        assertEquals(listOf(Finding(Rule.EXCEPTION_OVER, "ping")), check(ping.copy(allowedUntil = today.minusDays(1))))
    }

    @Test fun `5 - many small jobs are one big job`() = assertEquals(
        listOf(Finding(Rule.OVER_BUDGET, "app")),
        check(*Array(6) { sync.copy(name = "job$it", team = "team$it") }),
    )

    @Test fun `6 - one team may not eat the whole cake`() = assertEquals(
        listOf(Finding(Rule.TEAM_OVER_SHARE, "ads")),
        check(sync, sync.copy(name = "ads", team = "ads", every = 2.hours)),
    )

    @Test fun `7 - work on the charger is free`() = assertEquals(
        emptyList(),
        check(sync, sync.copy(name = "photos", every = 1.days, runsFor = 90.minutes, whileCharging = true)),
    )

    @Test fun `8 - short jobs still wake the radio`() = assertEquals(
        listOf(Finding(Rule.TOO_MANY_WAKE_UPS, "app")),
        check(
            sync.copy(name = "a", every = 1.hours, runsFor = 0.1.minutes),
            sync.copy(name = "b", every = 2.hours, runsFor = 0.1.minutes),
        ),
    )
}
