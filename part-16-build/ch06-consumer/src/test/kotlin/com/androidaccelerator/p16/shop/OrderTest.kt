package com.androidaccelerator.p16.shop

import com.androidaccelerator.p16.testdata.allTestData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** `testOrder` and `testBuyer` were written by our processor. Each test says only what matters. */
class OrderTest {
    @Test fun `five items ship for free`() {
        assertTrue(testOrder(items = 5).shippingIsFree())
        assertFalse(testOrder(items = 4).shippingIsFree())
    }

    @Test fun `a vip never pays`() = assertTrue(testOrder(buyer = testBuyer(vip = true)).shippingIsFree())

    @Test fun `the list knows them all`() = assertEquals(listOf("Buyer", "Order"), allTestData)
}
