package com.androidaccelerator.p12.ch02.frog

import com.androidaccelerator.p12.ch02.frog.Outcome.Answer
import com.androidaccelerator.p12.ch02.frog.Outcome.NoAnswer
import kotlin.test.Test
import kotlin.test.assertEquals

class WeatherFrogTest {
    private val frog = WeatherFrog()
    private val wifi = SystemView(networkId = 1, validated = true)

    private fun happened(vararg outcomes: Outcome, on: Long = 1) = outcomes.forEach { frog.onOutcome(on, it) }

    @Test fun `1 - without a network, it is offline`() = assertEquals(Weather.OFFLINE, frog.weather)

    @Test fun `2 - without experience, the system is right`() {
        frog.onSystem(wifi)
        assertEquals(Weather.ONLINE, frog.weather)
        frog.onSystem(wifi.copy(validated = false))
        assertEquals(Weather.OFFLINE, frog.weather)
    }

    @Test fun `3 - a hotel wants a room number`() {
        frog.onSystem(SystemView(networkId = 1, signInPage = true))
        assertEquals(Weather.SIGN_IN, frog.weather)
    }

    @Test fun `4 - one lost request is bad luck, three are weather`() {
        frog.onSystem(wifi)
        happened(NoAnswer, NoAnswer)
        assertEquals(Weather.ONLINE, frog.weather)
        happened(NoAnswer)
        assertEquals(Weather.OFFLINE, frog.weather)
    }

    @Test fun `5 - an error from the server is an answer`() {
        frog.onSystem(wifi)
        happened(NoAnswer, NoAnswer, NoAnswer, Answer(status = 500, tookMs = 90))
        assertEquals(Weather.ONLINE, frog.weather)
    }

    @Test fun `6 - an office network that only looks broken`() {
        frog.onSystem(SystemView(networkId = 1, validated = false))
        happened(Answer(status = 200, tookMs = 120))
        assertEquals(Weather.ONLINE, frog.weather)
    }

    @Test fun `7 - slow is when it is usually slow`() {
        frog.onSystem(wifi)
        happened(Answer(200, 100), Answer(200, 9_000), Answer(200, 100))
        assertEquals(Weather.ONLINE, frog.weather)
        happened(Answer(200, 4_000), Answer(200, 5_000), Answer(200, 4_500))
        assertEquals(Weather.SLOW, frog.weather)
    }

    @Test fun `8 - a new network starts with a clean slate`() {
        frog.onSystem(wifi)
        happened(NoAnswer, NoAnswer, NoAnswer)
        frog.onSystem(SystemView(networkId = 2, validated = true))
        assertEquals(Weather.ONLINE, frog.weather)
        happened(NoAnswer, NoAnswer, NoAnswer, on = 1) // late news from the old network
        assertEquals(Weather.ONLINE, frog.weather)
    }
}
