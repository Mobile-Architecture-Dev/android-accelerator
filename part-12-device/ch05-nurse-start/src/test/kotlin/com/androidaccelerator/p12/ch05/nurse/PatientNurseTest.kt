package com.androidaccelerator.p12.ch05.nurse

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class PatientNurseTest {
    private val started = mutableListOf<String>()
    private var closed = false
    private var refuse: String? = null
    private val nurse = PatientNurse(object : Link {
        override fun start(request: String): Boolean {
            if (request == refuse) return false
            started += request
            return true
        }
        override fun close() { closed = true }
    }, patience = 5.seconds)

    private fun TestScope.asking(request: String) = async { runCatching { nurse.ask(request) } }.also { runCurrent() }
    private fun TestScope.answer(value: String) { nurse.onAnswer(value); runCurrent() }

    @Test fun `1 - one question, one answer`() = runTest {
        val pulse = asking("pulse")
        answer("72")
        assertEquals("72", pulse.await().getOrThrow())
    }

    @Test fun `2 - the second question waits for the first answer`() = runTest {
        val pulse = asking("pulse"); val battery = asking("battery")
        assertEquals(listOf("pulse"), started)
        answer("72")
        assertEquals(listOf("pulse", "battery"), started)
        answer("90 %")
        assertEquals(listOf("72", "90 %"), awaitAll(pulse, battery).map { it.getOrThrow() })
    }

    @Test fun `3 - a refused question does not block the others`() = runTest {
        refuse = "pulse"
        val pulse = asking("pulse"); val battery = asking("battery")
        assertIs<RefusedException>(pulse.await().exceptionOrNull())
        answer("90 %")
        assertEquals("90 %", battery.await().getOrThrow())
    }

    @Test fun `4 - when the link is gone, everybody hears about it`() = runTest {
        val pulse = asking("pulse"); val battery = asking("battery")
        nurse.onLost()
        assertIs<LinkLostException>(pulse.await().exceptionOrNull())
        assertIs<LinkLostException>(battery.await().exceptionOrNull())
        assertEquals(listOf("pulse"), started)
        assertEquals(0, currentTime)
    }

    @Test fun `5 - no answer in time means that the link is broken`() = runTest {
        val pulse = asking("pulse"); val battery = asking("battery")
        advanceTimeBy(5_001)
        assertIs<LinkLostException>(pulse.await().exceptionOrNull())
        assertIs<LinkLostException>(battery.await().exceptionOrNull())
        assertTrue(closed)
    }

    @Test fun `6 - whoever leaves while waiting is never asked for`() = runTest {
        val pulse = asking("pulse")
        val leaving = launch { nurse.ask("name") }
        runCurrent()
        leaving.cancelAndJoin()
        val battery = asking("battery")
        answer("72"); answer("90 %")
        assertEquals(listOf("pulse", "battery"), started)
        assertEquals(listOf("72", "90 %"), awaitAll(pulse, battery).map { it.getOrThrow() })
    }

    @Test fun `7 - an answer to somebody who left is not given to the next one`() = runTest {
        val leaving = launch { nurse.ask("pulse") }
        runCurrent()
        leaving.cancel()
        val battery = asking("battery")
        answer("72")
        answer("90 %")
        assertEquals("90 %", battery.await().getOrThrow())
    }
}
