package com.androidaccelerator.p14.ch09.budget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

class BankTest {
    private val bank: Bank = ErrorBudgetBank()
    private val goal = Goal(target = 0.998, windowHours = 672)
    private fun hours(count: Int, sessions: Long = 10_000, bad: Long) = List(count) { Hour(sessions, bad) }
    private fun assertNear(expected: Double, real: Double?) = assertEquals(expected, real!!, 0.001)

    @Test fun `half of the budget is spent`() = assertNear(0.5, bank.left(goal, hours(672, bad = 10)))

    @Test fun `what was before the window is forgiven`() = assertNear(1.0, bank.left(goal, hours(50, bad = 5_000) + hours(672, bad = 0)))

    @Test fun `an overdrawn account is negative`() = assertNear(-1.0, bank.left(goal, hours(672, bad = 40)))

    @Test fun `burn rate one is exactly as planned`() {
        assertNear(1.0, bank.burnRate(goal, hours(6, bad = 20), 6))
        assertNear(5.0, bank.burnRate(goal, hours(10, bad = 0) + hours(6, bad = 100), 6))
        assertNull(bank.burnRate(goal, hours(3, sessions = 0, bad = 0), 3))
    }

    @Test fun `a normal day is quiet`() = assertEquals(Alarm.NONE, bank.alarm(goal, hours(48, bad = 18)))

    @Test fun `it's burning brightly`() = assertEquals(Alarm.PAGE, bank.alarm(goal, hours(48, bad = 10) + hours(1, bad = 400)))

    @Test fun `it's smoldering`() = assertEquals(Alarm.TICKET, bank.alarm(goal, hours(48, bad = 10) + hours(6, bad = 150)))

    @Test fun `it's over already, so let them sleep`() =
        assertEquals(Alarm.NONE, bank.alarm(goal, hours(48, bad = 10) + hours(5, bad = 200) + hours(1, bad = 5)))

    @Test fun `three people at night aren't a trend`() = assertEquals(Alarm.NONE, bank.alarm(goal, hours(47, sessions = 40, bad = 0) + Hour(3, 1)))

    @Test fun `a rollout needs patience, and then a clear answer`() {
        val old = Hour(1_000_000, 2_000)
        assertEquals(Rollout.WAIT, bank.rollout(old, Hour(900, 30)))
        assertEquals(Rollout.CONTINUE, bank.rollout(old, Hour(10_000, 25)))
        assertEquals(Rollout.STOP, bank.rollout(old, Hour(10_000, 60)))
        assertEquals(Rollout.CONTINUE, bank.rollout(old, Hour(10_000, 12)))
    }
}
