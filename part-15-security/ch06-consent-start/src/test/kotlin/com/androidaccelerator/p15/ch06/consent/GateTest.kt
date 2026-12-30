package com.androidaccelerator.p15.ch06.consent

import com.androidaccelerator.p15.ch06.consent.Purpose.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GateTest {
    private val log = mutableListOf<String>()
    private inner class FakeSdk(override val name: String, override val purpose: Purpose) : Sdk {
        override fun start() { log += "$name starts" }
        override fun stop() { log += "$name stops" }
        override fun forget() { log += "$name forgets" }
    }
    private val store = object : ConsentStore { override var decision: Decision? = null }
    private val sdks = listOf(FakeSdk("Counter", ANALYTICS), FakeSdk("Banner", ADS))
    private fun gate(version: Int = 1): ConsentGate = StrictGate(sdks, store, version)

    @Test fun `silence isn't a yes`() {
        val gate = gate(); gate.onAppStart()
        assertEquals(emptyList(), log)
        assertTrue(gate.mustAsk())
    }

    @Test fun `a yes to one thing isn't a yes to everything`() {
        val gate = gate(); gate.onAppStart(); gate.onDecision(setOf(ANALYTICS), 1)
        assertEquals(listOf("Counter starts"), log)
        assertFalse(gate.mustAsk())
    }

    @Test fun `no is an answer, so we don't ask again`() {
        gate().onDecision(emptySet(), 1)
        val tomorrow = gate(); tomorrow.onAppStart()
        assertFalse(tomorrow.mustAsk()); assertEquals(emptyList(), log)
    }

    @Test fun `after a restart, the answer still counts, once`() {
        gate().onDecision(setOf(ADS), 1); log.clear()
        val gate = gate(); gate.onAppStart(); gate.onAppStart()
        assertEquals(listOf("Banner starts"), log)
    }

    @Test fun `taking it back stops and deletes`() {
        val gate = gate(); gate.onDecision(setOf(ANALYTICS, ADS), 1); log.clear()
        gate.onDecision(setOf(ANALYTICS), 2)
        assertEquals(listOf("Banner stops", "Banner forgets"), log)
    }

    @Test fun `a new text needs a new answer`() {
        gate(1).onDecision(setOf(ANALYTICS), 1); log.clear()
        val gate = gate(2); gate.onAppStart()
        assertTrue(gate.mustAsk()); assertEquals(emptyList(), log)
    }

    @Test fun `the kill switch wins over every yes`() {
        val gate = gate(); gate.onDecision(setOf(ADS), 1)
        gate.onKillList(setOf("Banner"))
        gate.onDecision(setOf(ADS), 2)
        assertEquals(listOf("Banner starts", "Banner stops"), log)
        gate.onKillList(emptySet())
        assertEquals("Banner starts", log.last())
    }
}
