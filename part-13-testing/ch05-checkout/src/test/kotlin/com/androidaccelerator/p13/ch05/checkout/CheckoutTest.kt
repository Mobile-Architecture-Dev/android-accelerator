package com.androidaccelerator.p13.ch05.checkout

import com.androidaccelerator.p13.ch05.orders.FakeOrders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckoutTest {
    @Test fun `not the same book twice`() {
        val orders = FakeOrders("Emma") // 👈 from the other module
        assertFalse(Checkout(orders).buy("Emma"))
        assertTrue(Checkout(orders).buy("Dune"))
        assertEquals(listOf("Emma", "Dune"), orders.all())
    }
}
