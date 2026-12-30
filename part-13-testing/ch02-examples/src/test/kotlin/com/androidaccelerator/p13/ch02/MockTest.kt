package com.androidaccelerator.p13.ch02

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever

private suspend fun needsUmbrella(weather: Weather, city: String) = weather.chanceOfRain(city) >= 40

private fun interface Printer {
    fun print(lines: List<String>)
}

class MockTest {
    @Test fun `with MockK`() = runTest {
        val weather = mockk<Weather>()
        coEvery { weather.chanceOfRain("Oslo") } returns 80
        coEvery { weather.chanceOfRain("Atlantis") } throws IOException("No such city")

        assertTrue(needsUmbrella(weather, "Oslo"))
        assertThrows<IOException> { needsUmbrella(weather, "Atlantis") }
        coVerify(exactly = 1) { weather.chanceOfRain("Oslo") }
    }

    @Test fun `with Mockito-Kotlin`() = runTest {
        val weather = mock<Weather>()
        whenever { weather.chanceOfRain("Oslo") } doReturn 80

        assertTrue(needsUmbrella(weather, "Oslo"))
        verifyBlocking(weather) { chanceOfRain("Oslo") }
    }

    @Test fun `MockK says what is missing, Mockito answers null`() = runTest {
        val strict = assertThrows<Throwable> { needsUmbrella(mockk(), "Oslo") }
        println("MOCKK without a rule: ${strict.message?.lines()?.first()}")
        val polite = assertThrows<NullPointerException> { needsUmbrella(mock(), "Oslo") } // 👈 it answered null
        println("MOCKITO without a rule: ${polite.message}")
    }

    @Test fun `trap 1 - a relaxed mock answers questions that nobody thought about`() = runTest {
        val weather = mockk<Weather>(relaxed = true)
        // Forgot to say what the weather is like. The test is green anyway: 0 percent.
        assertFalse(needsUmbrella(weather, "Oslo"))
    }

    @Test fun `better - only functions without an answer are relaxed`() = runTest {
        val weather = mockk<Weather>(relaxUnitFun = true)
        weather.report("Wet feet") // returns Unit, so it's fine
        assertThrows<Throwable> { needsUmbrella(weather, "Oslo") } // a question, so it needs a rule
    }

    @Test fun `trap 2 - verify means at least once`() {
        val weather = mockk<Weather>(relaxUnitFun = true)
        repeat(3) { weather.report("Wet feet") }
        verify { weather.report("Wet feet") } // green, although it was sent three times
        assertThrows<AssertionError> { verify(exactly = 1) { weather.report(any()) } }
    }

    @Test fun `trap 3 - a mock remembers the list, not what was in it`() {
        val printer = mockk<Printer>(relaxUnitFun = true)
        val lines = mutableListOf("Milk")
        printer.print(lines)
        lines.clear()
        assertThrows<AssertionError> { verify { printer.print(listOf("Milk")) } } // 👈 but it was printed!
        verify { printer.print(emptyList()) } // 👈 this never happened, and it's green
    }

    @Test fun `trap 4 - any() everywhere checks nothing`() {
        val weather = mockk<Weather>()
        val text = slot<String>()
        every { weather.report(capture(text)) } returns Unit
        weather.report("Sunny in Oslo")
        verify { weather.report(any()) } // says only: something was reported
        assertEquals("Sunny in Oslo", text.captured) // says what
    }
}
