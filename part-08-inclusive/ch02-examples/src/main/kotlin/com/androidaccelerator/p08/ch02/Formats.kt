package com.androidaccelerator.p08.ch02

import android.icu.text.CompactDecimalFormat
import android.icu.text.ListFormatter
import android.icu.text.NumberFormat
import android.icu.util.Currency
import android.text.format.DateFormat
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** The currency belongs to the price, and never to the language of the phone. */
data class Money(val amount: BigDecimal, val currency: String)

fun Money.format(locale: Locale): String = NumberFormat.getCurrencyInstance(locale)
    .also { it.currency = Currency.getInstance(currency) } // 👈 without this line: the user's currency, and the wrong price
    .format(amount)

fun Instant.format(locale: Locale, zone: ZoneId): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale).withZone(zone).format(this)

/** You say what you want to show, and the language decides the order. */
fun Instant.weekdayAndDay(locale: Locale, zone: ZoneId): String =
    DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEMMMMd"), locale).withZone(zone).format(this)

fun Long.short(locale: Locale): String =
    CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT).format(this)

fun List<String>.joinNicely(locale: Locale): String = ListFormatter.getInstance(locale).format(this)

/** For machines: file names, URLs, JSON. Here, the language must not have a say. */
fun BigDecimal.forTheServer(): String = String.format(Locale.ROOT, "%.2f", this)
