package com.androidaccelerator.p08.ch02

import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FormatsTest {
    private val now = Instant.parse("2026-12-29T23:30:00Z")
    private val utc = ZoneId.of("UTC")
    private fun String.locale() = Locale.forLanguageTag(this)

    /** Some languages use spaces that look like a normal one, but aren't. */
    private fun String.plain() = replace(Regex("[\\u00A0\\u202F]"), " ")

    @Test fun `the same price, four spellings, and always euros`() {
        val price = Money(BigDecimal("1234567.5"), "EUR")
        assertEquals("€1,234,567.50", price.format("en-US".locale()))
        assertEquals("1.234.567,50 €", price.format("de-DE".locale()).plain())
        assertEquals("1 234 567,50 €", price.format("pl-PL".locale()).plain())
        assertEquals("€12,34,567.50", price.format("hi-IN".locale()))
    }

    @Test fun `yen have no decimals`() =
        assertEquals("¥1,235", Money(BigDecimal("1234.6"), "JPY").format("en-US".locale()))

    @Test fun `the same second, two dates`() {
        assertEquals("29 Dec 2026, 23:30", now.format("en-GB".locale(), utc))
        assertEquals("30 Dec 2026, 08:30", now.format("en-GB".locale(), ZoneId.of("Asia/Tokyo")))
        assertEquals("Dec 29, 2026, 11:30 PM", now.format("en-US".locale(), utc).plain())
        assertEquals("29.12.2026, 23:30", now.format("de-DE".locale(), utc))
    }

    @Test fun `weekday and day, in the order of the language`() {
        assertEquals("Tuesday, December 29", now.weekdayAndDay("en-US".locale(), utc))
        assertEquals("Dienstag, 29. Dezember", now.weekdayAndDay("de-DE".locale(), utc))
        assertEquals("12月29日火曜日", now.weekdayAndDay("ja-JP".locale(), utc))
    }

    @Test fun `short numbers and lists`() {
        assertEquals("1.2M", 1_234_567L.short("en-US".locale()))
        assertEquals("1,2 Mio.", 1_234_567L.short("de-DE".locale()).plain())
        assertEquals("123万", 1_234_567L.short("ja-JP".locale()))
        assertEquals("A, B, and C", listOf("A", "B", "C").joinNicely("en-US".locale()))
        assertEquals("A, B und C", listOf("A", "B", "C").joinNicely("de-DE".locale()))
    }

    @Test fun `a price for the server doesn't speak Arabic`() {
        val amount = BigDecimal("1234.5")
        assertEquals("1234,50", String.format("de-DE".locale(), "%.2f", amount))
        assertEquals("١٢٣٤٫٥٠", String.format("ar-EG".locale(), "%.2f", amount))
        assertEquals("1234.50", amount.forTheServer())
    }
}
