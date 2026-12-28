package com.androidaccelerator.p01.ch01.zoo

import com.androidaccelerator.p01.ch01.zoo.legacy.OrderUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import com.androidaccelerator.p01.ch01.zoo.legacy.Order as LegacyOrder

/** Acceptance tests for the lab: old code versus new code on the same inputs. */
class UtilZooTest {
    @Test
    fun `status codes become a type`() {
        for (code in 0..2) assertEquals(OrderUtils.statusLabel(code), OrderStatus.fromCode(code)?.label)
        assertNull(OrderStatus.fromCode(99))
    }

    @Test
    fun `new formatter matches the old one`() {
        for (minor in listOf(0L, 5L, 99L, 100L, 123_456L, -5L, -250L)) {
            for (plus in listOf(true, false)) {
                val expected = OrderUtils.formatPrice(minor, "XTS", plus)   // XTS: ISO test currency
                assertEquals(expected, Money(minor).format("XTS", plus))
            }
        }
    }

    @Test
    fun `masking matches the old one`() {
        for (email in listOf(null, "", "  ", "@x.com", "nope", "ana@mail.test")) {
            assertEquals(OrderUtils.maskEmail(email), email.maskedEmail())
        }
    }

    private val legacyOrders = List(100) { LegacyOrder("o$it", null, it % 3, it * 100L) }
    private val orders = legacyOrders.map {
        Order(it.id, it.email, OrderStatus.fromCode(it.status)!!, Money(it.totalMinor))
    }

    @Test
    fun `search returns the same ids`() {
        for (limit in listOf(1, 3, 1_000)) {
            assertEquals(
                OrderUtils.firstBigOrderIds(legacyOrders, 1_000, limit),
                orders.firstBigOpenOrderIds(Money(1_000), limit),
            )
        }
    }

    @Test
    fun `search stops reading once it has enough`() {
        var reads = 0
        val counting = object : AbstractList<Order>() {
            override val size = orders.size
            override fun get(index: Int): Order = orders[index].also { reads++ }
        }
        assertEquals(listOf("o0", "o1"), counting.firstBigOpenOrderIds(Money(0), limit = 2))
        assertEquals(2, reads)
    }

    @Test
    fun `footer loads once and only when printing`() {
        var loads = 0
        val printer = ReceiptPrinter("XTS") { loads++; "Thanks!" }
        assertEquals(0, loads)
        assertEquals("o1: On its way\n1.00 XTS\nThanks!", printer.print(orders[1]))
        printer.print(orders[2])
        assertEquals(1, loads)
    }
}
