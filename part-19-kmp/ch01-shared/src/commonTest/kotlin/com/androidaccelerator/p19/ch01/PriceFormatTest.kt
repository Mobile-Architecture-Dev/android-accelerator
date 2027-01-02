package com.androidaccelerator.p19.ch01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PriceFormatTest {
    @Test fun english_prices_look_the_same_everywhere() =
        assertEquals("$1,234.50", formatPrice(Cents(123_450), "USD", "en-US"))

    @Test fun german_prices_have_a_space_that_is_not_a_space() {
        val price = formatPrice(Cents(1250), "EUR", "de-DE")
        println("de-DE: " + price.map { if (it.code > 127) "U+" + it.code.toString(16).padStart(4, '0') else it.toString() })
        assertTrue(price.startsWith("12,50"))
        assertTrue(price.endsWith("€"))
        assertEquals('\u00A0', price[5]) // A non-breaking space.
    }

    @Test fun nobody_loses_the_cents() = assertTrue(formatPrice(Cents(123_450), "EUR", "ja-JP").endsWith("234.50"))

    @Test fun other_languages_for_comparison() {
        for (tag in listOf("fr-FR", "de-CH", "hi-IN", "ar-EG", "pl-PL", "ja-JP", "pt-BR", "de-AT", "nl-NL")) {
            val price = formatPrice(Cents(123_450), "EUR", tag)
            println("$tag: " + price.map { if (it.code > 127) "<" + it.code.toString(16) + ">" else "$it" }.joinToString(""))
        }
    }
}
