package com.androidaccelerator.p01.ch04.upgrade

import kotlin.test.Test
import kotlin.test.assertEquals

class UpgradeTest {
    private val messages = mutableListOf<String>()
    private val log = object : ExportLog {
        override fun add(message: String) { messages += message }
    }
    private val lines = listOf(ReceiptLine("Tea", 300), ReceiptLine(null, 50), ReceiptLine("Mug", 900))

    // In the starter, the log is a normal parameter. Change this line when you make it a context parameter.
    private fun export() = context(log) { exportReceipt("A-7", lines) }

    @Test
    fun `texts stay the same`() {
        assertEquals("We're packing your order", statusText(OrderStatus.Preparing))
        assertEquals("Arriving today", statusText(OrderStatus.Shipped(daysLeft = 0)))
        assertEquals("Arriving in 2 days", statusText(OrderStatus.Shipped(daysLeft = 2)))
        assertEquals("Delivered to Ana", statusText(OrderStatus.Delivered("Ana")))
        assertEquals("Delivered", statusText(OrderStatus.Delivered(null)))
    }

    @Test
    fun `the status that was added last month has a text`() {
        assertEquals("Returned. Your refund is on its way", statusText(OrderStatus.Returned(1_200)))
    }

    @Test
    fun `the receipt is sorted by name`() {
        assertEquals(listOf("Mug: 900", "Tea: 300"), export().lines().drop(1))
    }

    @Test
    fun `the header and the log stay the same`() {
        assertEquals("""{"${'$'}schema": "receipt/v1", "${'$'}id": "A-7"}""", export().lines().first())
        assertEquals(listOf("skipped a line of 50", "exported A-7"), messages)
    }

    @Test
    fun `the tracker keeps one field`() {
        val tracker = OrderTracker().apply { onUpdate(OrderStatus.Shipped(1)) }
        assertEquals(OrderStatus.Shipped(1), tracker.status.value)
        assertEquals(listOf("status"), OrderTracker::class.java.declaredFields.map { it.name })
    }
}
