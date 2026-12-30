package com.androidaccelerator.p13.ch05.orders

import org.junit.Assert.assertEquals
import org.junit.Test

class FakeOrdersTest {
    @Test fun `the fake is tested where it lives`() {
        assertEquals(listOf("Emma", "Dune"), FakeOrders("Emma").apply { add("Dune") }.all())
    }
}
