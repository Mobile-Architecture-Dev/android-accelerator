package com.androidaccelerator.p09.ch07.product

import com.androidaccelerator.p09.ch07.cart.api.Cart
import com.androidaccelerator.p09.ch07.cart.api.CartRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.emptyFlow

class ProductPageTest {
    @Test fun `tested without the real cart`() {
        val log = mutableListOf<Any>()
        val cart = object : Cart { override val count = emptyFlow<Int>(); override fun add(productId: String) { log += productId } }
        ProductPage(cart) { log += it }.buy("lamp")
        assertEquals(listOf("lamp", CartRoute), log)
    }
}
