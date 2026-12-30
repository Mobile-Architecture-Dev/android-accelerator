package com.androidaccelerator.p15.ch04.doorkeeper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DoorkeeperTest {
    private val door: Doorkeeper = PatientDoorkeeper("com.example.bank")
    private val good = Verdict("com.example.bank", "hash-1", 1_000, "PLAY_RECOGNIZED", setOf("MEETS_DEVICE_INTEGRITY"), "LICENSED")
    private val money = Request("hash-1", Risk.MONEY)
    private fun decide(verdict: Verdict?, request: Request = money, now: Long = 2_000) = door.decide(request, verdict, now)

    @Test fun `everything's fine, come in`() = assertEquals(Answer.Allow, decide(good))

    @Test fun `a ticket for ten dollars doesn't pay for ten thousand`() {
        assertIs<Answer.Refuse>(decide(good.copy(requestHash = "hash-of-another-transfer")))
    }

    @Test fun `a ticket from another app, or from yesterday`() {
        assertIs<Answer.Refuse>(decide(good.copy(packageName = "com.evil")))
        assertIs<Answer.Refuse>(decide(good, now = 1_000 + 120_001))
        assertIs<Answer.Refuse>(decide(good.copy(timestampMs = 9_000), now = 2_000)) // from the future
    }

    @Test fun `every ticket works once`() {
        assertEquals(Answer.Allow, decide(good))
        assertIs<Answer.Refuse>(decide(good, now = 2_500))
    }

    @Test fun `somebody has rebuilt our app`() {
        assertIs<Answer.Refuse>(decide(good.copy(app = "UNRECOGNIZED_VERSION"), Request("hash-1", Risk.READ)))
    }

    @Test fun `a strange phone may read, but for money we ask again`() {
        val strange = good.copy(device = emptySet())
        assertEquals(Answer.Allow, decide(strange, Request("hash-1", Risk.READ)))
        assertIs<Answer.StepUp>(decide(strange.copy(timestampMs = 1_500)))
    }

    @Test fun `Play is down, and we're still open`() {
        assertEquals(Answer.Allow, decide(null, Request("hash-1", Risk.READ)))
        assertIs<Answer.StepUp>(decide(null))
    }
}
