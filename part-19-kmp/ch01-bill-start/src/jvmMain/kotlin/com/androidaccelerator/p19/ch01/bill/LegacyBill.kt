package com.androidaccelerator.p19.ch01.bill

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

/** The Android version of the bill, as it has been in the app for years. Don't change it: it's your reference. */
class LegacyBill(private val happyHourPercent: Int) {
    private val amounts = ConcurrentHashMap<String, Int>()

    fun add(dish: String, count: Int) { amounts.merge(dish, count, Int::plus) }

    fun total(prices: Map<String, BigDecimal>, now: Instant, zone: ZoneId): BigDecimal {
        val sum = amounts.entries.sumOf { (dish, count) -> prices.getValue(dish) * count.toBigDecimal() }
        val percent = if (now.atZone(zone).hour in 17..18) 100 - happyHourPercent else 100
        return (sum * percent.toBigDecimal()).divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
    }
}
