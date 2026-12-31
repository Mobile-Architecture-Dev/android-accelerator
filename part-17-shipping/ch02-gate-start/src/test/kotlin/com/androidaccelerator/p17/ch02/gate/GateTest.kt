package com.androidaccelerator.p17.ch02.gate

import kotlin.test.Test
import kotlin.test.assertEquals

class GateTest {
    private val gate: Gate = MyGate()
    private val policy = Policy(minVersion = 40, recommendedVersion = 50)
    private fun check(expected: Decision, now: Situation) = assertEquals(expected, gate.decide(now))

    @Test fun `1 new enough - come in`() = check(Decision.Open, Situation(50, policy, storeOffers = 50))

    @Test fun `2 a bit old - a friendly hint`() = check(Decision.Suggest, Situation(45, policy, storeOffers = 50))

    @Test fun `3 too old, and there's something newer - block`() = check(Decision.Block, Situation(39, policy, storeOffers = 50))

    @Test fun `4 too old, but the store has nothing for this phone`() =
        check(Decision.Limited, Situation(39, policy, storeOffers = 39))

    @Test fun `5 the offer is newer, and still too old`() = check(Decision.Limited, Situation(30, policy, storeOffers = 38))

    @Test fun `6 first start in a tunnel`() = check(Decision.Open, Situation(39, policy = null, storeOffers = null))

    @Test fun `7 a typo on the server doesn't lock out everybody`() =
        check(Decision.Limited, Situation(50, Policy(minVersion = 5000, recommendedVersion = 5000), storeOffers = 50))

    @Test fun `8 nobody is thrown out while paying`() = check(Decision.Open, Situation(39, policy, storeOffers = 50, busy = true))

    @Test fun `9 no hint two days in a row`() =
        check(Decision.Open, Situation(45, policy, storeOffers = 50, daysSinceLastAsked = 1))

    @Test fun `10 no hint if there's nothing to update to`() = check(Decision.Open, Situation(45, policy, storeOffers = 45))
}
