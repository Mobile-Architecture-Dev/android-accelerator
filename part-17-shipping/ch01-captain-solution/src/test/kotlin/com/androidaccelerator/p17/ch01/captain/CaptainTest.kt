package com.androidaccelerator.p17.ch01.captain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CaptainTest {
    private val captain: Captain = MyCaptain()
    private val fine = Look(percent = 5, hoursAtThisStep = 30, new = Health(20_000, 100), old = Health(400_000, 2_000))

    @Test fun `1 healthy, enough people, a full day - the next step`() =
        assertEquals(Order.Raise(20), captain.decide(fine))

    @Test fun `2 clearly worse than the old version - halt, also in the first hour`() {
        assertIs<Order.Halt>(captain.decide(fine.copy(hoursAtThisStep = 1, new = Health(5_000, 150))))
    }

    @Test fun `3 forty sessions without a crash don't prove anything`() {
        assertIs<Order.Wait>(captain.decide(fine.copy(percent = 1, new = Health(40, 0))))
    }

    @Test fun `4 one crash in forty sessions doesn't prove anything either`() {
        assertIs<Order.Wait>(captain.decide(fine.copy(percent = 1, new = Health(40, 1))))
    }

    @Test fun `5 a full day has a night - many sessions in three hours aren't enough`() {
        assertIs<Order.Wait>(captain.decide(fine.copy(hoursAtThisStep = 3)))
    }

    @Test fun `6 the old version crashes just as often - this release isn't to blame`() {
        val bad = fine.copy(new = Health(20_000, 400), old = Health(400_000, 8_000))
        assertEquals(Order.Raise(20), captain.decide(bad))
    }

    @Test fun `7 twice as bad as before, although still below one percent`() {
        val worse = fine.copy(new = Health(20_000, 160), old = Health(400_000, 1_200))
        assertIs<Order.Halt>(captain.decide(worse))
    }

    @Test fun `8 wrong amounts of money don't crash`() {
        assertIs<Order.Halt>(captain.decide(fine.copy(blocker = "total is 0.00")))
    }

    @Test fun `9 a halted release stays halted until a person decides`() {
        assertIs<Order.Wait>(captain.decide(fine.copy(halted = true)))
    }

    @Test fun `10 at 100 percent, the captain may go to bed`() =
        assertEquals(Order.Done, captain.decide(fine.copy(percent = 100)))
}
