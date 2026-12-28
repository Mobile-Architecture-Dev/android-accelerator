package com.androidaccelerator.p01.ch01.zoo

import com.androidaccelerator.p01.ch01.zoo.legacy.OrderUtils
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Pins down what the Java code does today, odd corners included. It passes before you change anything.
 * Add your own old-versus-new tests next to it.
 */
class LegacyBehaviorTest {
    @Test
    fun `price formatting`() {
        val expected = mapOf(
            0L to "0.00", 5L to "0.05", 99L to "0.99", 100L to "1.00",
            123_456L to "1234.56", -5L to "-0.05", -250L to "-2.50",
        )
        for ((minor, text) in expected) {
            assertEquals("$text XTS", OrderUtils.formatPrice(minor, "XTS"))
            val plus = if (minor > 0) "+" else ""
            assertEquals("$plus$text XTS", OrderUtils.formatPrice(minor, "XTS", true))
        }
    }

    @Test
    fun `email masking`() {
        val expected = mapOf(
            null to "(no email)", "" to "(no email)", "  " to "(no email)",
            "@x.com" to "***", "nope" to "***", "ana@mail.test" to "a***@mail.test",
        )
        for ((email, text) in expected) assertEquals(text, OrderUtils.maskEmail(email))
    }

    @Test
    fun `unknown status gives a blank label`() = assertEquals("", OrderUtils.statusLabel(99))
}
