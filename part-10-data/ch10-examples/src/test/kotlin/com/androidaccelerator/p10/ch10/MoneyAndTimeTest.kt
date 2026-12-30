package com.androidaccelerator.p10.ch10

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Currency
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class MoneyAndTimeTest {
    private fun usd(cents: Long) = Money(cents, Currency.getInstance("USD"))

    @Test fun `a Double can't hold ten cents`() {
        println("DOUBLE 0.1+0.2=${0.1 + 0.2} | ten dimes=${(1..10).sumOf { 0.1 }} | 1.15*100=${1.15 * 100} toInt=${(1.15 * 100).toInt()} | ${BigDecimal(0.1)}")
        println("FLOAT ${16_777_217f.toLong()} | million*0.1=${(1..1_000_000).sumOf { 0.1 }}")
        assertNotEquals(0.3, 0.1 + 0.2); assertEquals(114, (1.15 * 100).toInt()); assertEquals(115, BigDecimal("1.15").movePointRight(2).intValueExact())
    }

    @Test fun `BigDecimal has its own trap`() { assertNotEquals(BigDecimal("1.0"), BigDecimal("1.00")); assertEquals(0, BigDecimal("1.0").compareTo(BigDecimal("1.00"))) }

    @Test fun `money`() {
        assertEquals(usd(30), usd(10) + usd(20)); assertFailsWith<IllegalArgumentException> { usd(1) + Money(1, Currency.getInstance("EUR")) }
        assertEquals(listOf(34L, 33L, 33L), usd(100).split(3).map { it.minor }); assertEquals(usd(-100), usd(-100).split(3).reduce(Money::plus))
        assertFailsWith<ArithmeticException> { usd(Long.MAX_VALUE) + usd(1) }
    }

    @Test fun `half a cent goes where?`() {
        assertEquals(listOf(2L, 4L, 4L), listOf(25L, 35L, 45L).map { usd(it).percent(BigDecimal.TEN).minor }); assertEquals(listOf(3L, 4L, 5L), listOf(25L, 35L, 45L).map { usd(it).percent(BigDecimal.TEN, RoundingMode.HALF_UP).minor })
        val lines = List(3) { usd(99) }; val perLine = lines.map { it.percent(BigDecimal("8.25")) }.reduce(Money::plus); val onTotal = lines.reduce(Money::plus).percent(BigDecimal("8.25")); println("TAX per line $perLine, on total $onTotal")
        assertNotEquals(perLine, onTotal)
    }

    @Test fun `the same money for different readers`() {
        for ((code, minor) in listOf("USD" to 123456L, "EUR" to 123456L, "JPY" to 1234L, "KWD" to 1234567L)) for (tag in listOf("en-US", "de-DE", "ja-JP", "fr-FR", "ar-EG"))
            println("FMT $code $tag ${Money(minor, Currency.getInstance(code)).format(Locale.forLanguageTag(tag))}")
        assertEquals("$1,234.56", usd(123456).format(Locale.US)); assertEquals("1.234,56\u00a0$", usd(123456).format(Locale.GERMANY)); assertEquals("¥1,234", Money(1234, Currency.getInstance("JPY")).format(Locale.US))
        assertEquals("KWD1,234.567", Money(1234567, Currency.getInstance("KWD")).format(Locale.US).replace("\u00a0", ""))
    }

    @Test fun `one moment, two days`() {
        val moment = Instant.parse("2026-12-31T23:30:00Z"); assertEquals(LocalDate.of(2026, 12, 31), dayOf(moment, ZoneId.of("America/New_York"))); assertEquals(LocalDate.of(2027, 1, 1), dayOf(moment, ZoneId.of("Europe/Berlin")))
    }

    @Test fun `days that don't have 24 hours`() {
        val ny = ZoneId.of("America/New_York"); val a = LocalDate.of(2026, 3, 8)
        assertEquals(23, Duration.between(a.atStartOfDay(ny), a.plusDays(1).atStartOfDay(ny)).toHours())
        val now = Instant.parse("2026-03-07T14:00:00Z"); val next = nextReminder(now, LocalTime.of(8, 0), ny); assertEquals(8, next.atZone(ny).hour); assertEquals(9, now.plus(Duration.ofHours(23)).atZone(ny).hour)
        println("DST next=$next, +24h from 8:00=${Instant.parse("2026-03-07T13:00:00Z").plus(Duration.ofHours(24)).atZone(ny)}")
        assertEquals(Instant.parse("2026-03-09T03:59:59.999999999Z"), lastMoment(a, ny))
    }

    @Test fun `the 31st`() {
        val jan = LocalDate.of(2026, 1, 31); assertEquals(LocalDate.of(2026, 2, 28), payday(jan, 1)); assertEquals(LocalDate.of(2026, 3, 31), payday(jan, 2)); assertEquals(LocalDate.of(2026, 3, 28), jan.plusMonths(1).plusMonths(1))
    }
}
