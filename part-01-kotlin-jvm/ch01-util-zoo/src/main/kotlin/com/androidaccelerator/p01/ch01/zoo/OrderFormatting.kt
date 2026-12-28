package com.androidaccelerator.p01.ch01.zoo

fun String?.maskedEmail(): String {
    if (isNullOrBlank()) return "(no email)"
    val at = indexOf('@')
    return if (at <= 0) "***" else "${first()}***${substring(at)}"
}

fun Money.format(currency: String, showPlus: Boolean = false): String {
    val sign = when {
        minorUnits < 0 -> "-"
        showPlus && minorUnits > 0 -> "+"
        else -> ""
    }
    val abs = kotlin.math.abs(minorUnits)
    val cents = (abs % 100).toString().padStart(2, '0')
    return "$sign${abs / 100}.$cents $currency"
}

fun List<Order>.firstBigOpenOrderIds(minTotal: Money, limit: Int): List<String> =
    asSequence()                                               // 👈 stop at `limit`
        .filter { it.status.isOpen && it.total >= minTotal }
        .map { it.id }
        .take(limit)
        .toList()
