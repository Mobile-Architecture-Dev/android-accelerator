package com.androidaccelerator.p10.ch10

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Whole cents (or yen, or fils), and never without a currency. */
data class Money(val minor: Long, val currency: Currency) {
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "$currency + ${other.currency}: at which rate?" }
        return copy(minor = Math.addExact(minor, other.minor)) // an overflow is an error, and not a negative salary
    }

    /** The only place where we round, and everybody can see how. */
    fun percent(rate: BigDecimal, rounding: RoundingMode = RoundingMode.HALF_EVEN): Money =
        copy(minor = BigDecimal(minor).multiply(rate).movePointLeft(2).setScale(0, rounding).longValueExact())

    /** 100 split by 3 is 34 + 33 + 33. Nobody loses a cent. */
    fun split(parts: Int): List<Money> {
        val each = minor.floorDiv(parts); val rest = minor.mod(parts)
        return List(parts) { copy(minor = each + if (it < rest) 1 else 0) }
    }

    /** With digits as the *currency* wants them, and signs as the *person* reads them. */
    fun format(locale: Locale): String = NumberFormat.getCurrencyInstance(locale).also {
        it.currency = currency
        it.minimumFractionDigits = currency.defaultFractionDigits
        it.maximumFractionDigits = currency.defaultFractionDigits
    }.format(BigDecimal.valueOf(minor, currency.defaultFractionDigits)) // 👈 a BigDecimal, no detour over Double
}
