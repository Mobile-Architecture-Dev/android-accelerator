package com.androidaccelerator.p19.ch01.bill

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BillTest {
    private val noon = 1_798_891_200L // 2027-01-02, 12:00 in UTC
    private val hour = 3600L
    private val prices = mapOf("Soup" to 1249L, "Bread" to 305L)

    private fun bill(at: Long = noon, zone: String = "UTC") = Bill(happyHourPercent = 50, zone) { at }

    @Test fun adds_up_all_the_dishes() {
        val bill = bill().apply { add("Soup", 2); add("Bread", 1) }
        assertEquals(2803, bill.totalCents(prices))
    }

    @Test fun the_same_dish_twice_is_counted_together() = runTest {
        val bill = bill().apply { add("Soup", 1); add("Soup", 2) }
        assertEquals(mapOf("Soup" to 3), bill.amounts.first())
    }

    @Test fun no_dish_is_ordered_zero_times() {
        assertFailsWith<IllegalArgumentException> { bill().add("Soup", 0) }
    }

    @Test fun half_a_cent_is_rounded_up_in_the_happy_hour() {
        val bill = bill(at = noon + 5 * hour).apply { add("Soup", 1) }
        assertEquals(625, bill.totalCents(prices)) // 624.5
    }

    @Test fun the_happy_hour_ends_at_seven() {
        val lastSecond = bill(at = noon + 7 * hour - 1).apply { add("Soup", 2) }
        val seven = bill(at = noon + 7 * hour).apply { add("Soup", 2) }
        assertEquals(listOf(1249L, 2498L), listOf(lastSecond, seven).map { it.totalCents(prices) })
    }

    @Test fun the_hour_is_the_one_at_the_users_place() {
        val kolkata = bill(at = noon, zone = "Asia/Kolkata").apply { add("Soup", 2) } // 17:30 there
        assertEquals(1249, kolkata.totalCents(prices))
    }

    @Test fun an_unknown_dish_is_an_error() {
        val bill = bill().apply { add("Cake", 1) }
        assertFailsWith<NoSuchElementException> { bill.totalCents(prices) }
    }

    @Test fun the_receipt_keeps_the_zero() {
        assertEquals(listOf("12.05", "0.07", "3.00"), listOf(1205L, 7L, 300L).map { bill().receiptAmount(it) })
    }

    @Test fun a_thousand_guests_at_once_lose_nothing() = runTest {
        val bill = bill()
        repeat(1000) { launch(Dispatchers.Default) { bill.add("Soup", 1) } }
        testScheduler.advanceUntilIdle()
        assertEquals(1000, bill.amounts.first { it["Soup"] == 1000 }["Soup"])
    }
}
