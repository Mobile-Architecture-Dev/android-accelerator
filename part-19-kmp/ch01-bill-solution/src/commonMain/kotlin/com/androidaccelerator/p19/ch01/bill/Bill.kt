package com.androidaccelerator.p19.ch01.bill

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** The same bill as LegacyBill, without a single java.* import. Prices are whole cents. */
class Bill(
    private val happyHourPercent: Int,
    private val timeZone: String,
    private val now: () -> Long, // epoch seconds
) {
    private val _amounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val amounts: Flow<Map<String, Int>> = _amounts

    fun add(dish: String, count: Int) {
        require(count >= 1) { "count must be at least 1, but was $count" }
        _amounts.update { it + (dish to (it[dish] ?: 0) + count) }
    }

    fun totalCents(prices: Map<String, Long>): Long {
        val sum = _amounts.value.entries.sumOf { (dish, count) -> prices.getValue(dish) * count }
        val percent = if (hourOfDay(now(), timeZone) in 17..18) 100 - happyHourPercent else 100
        return (sum * percent + 50) / 100
    }

    fun receiptAmount(cents: Long): String = "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}
