package com.androidaccelerator.p13.ch02

import assertk.assertThat as assertKThat
import assertk.assertions.containsExactly
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

@DisplayName("The parking garage")
class ParkingTest {
    @ParameterizedTest(name = "{0} minutes cost {1} euros")
    @CsvSource(
        "0, 0",
        "30, 0", // 👈 the last free minute
        "31, 2", // 👈 and the first one that costs
        "60, 2",
        "61, 4",
        "1440, 15",
        "1441, 17",
    )
    fun fee(minutes: Int, euros: Int) = assertEquals(euros, parkingFee(minutes))

    @Nested
    inner class `When the clock runs backwards` {
        @Test fun `it says what's wrong`() {
            val problem = assertThrows<IllegalArgumentException> { parkingFee(-5) }
            assertEquals("Nobody parks for -5 minutes", problem.message)
        }
    }

    /** Four ways to say the same thing. Only the message is different. */
    @Test fun `who helps when it's red`() {
        val seen = listOf("Ada", "Bo")
        val wanted = listOf("Ada", "Cy")
        println("TRUE   " + message { assertTrue(seen == wanted) })
        println("EQUALS " + message { assertEquals(wanted, seen) })
        println("TRUTH  " + message { assertThat(seen).containsExactly("Ada", "Cy") })
        println("ASSERTK " + message { assertKThat(seen).containsExactly("Ada", "Cy") })
    }

    private fun message(check: () -> Unit) = assertThrows<AssertionError> { check() }.message
}
