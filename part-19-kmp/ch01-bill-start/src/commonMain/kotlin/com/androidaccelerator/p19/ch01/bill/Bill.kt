package com.androidaccelerator.p19.ch01.bill

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** The same bill as LegacyBill, without a single java.* import. Prices are whole cents. */
class Bill(
    private val happyHourPercent: Int,
    private val timeZone: String,
    private val now: () -> Long, // epoch seconds
) {
    /** TODO 1: the number of each dish, updated safely from several threads. */
    val amounts: Flow<Map<String, Int>> = emptyFlow()

    /** TODO 2: adding the same dish again increases its number. Counts below 1 are an error. */
    fun add(dish: String, count: Int) {}

    /** TODO 3: the sum in cents, minus happyHourPercent from 17:00 to 18:59. Half a cent is rounded up. */
    fun totalCents(prices: Map<String, Long>): Long = 0

    /** TODO 4: "12.05" for 1205 cents. String.format doesn't exist here. */
    fun receiptAmount(cents: Long): String = ""
}
