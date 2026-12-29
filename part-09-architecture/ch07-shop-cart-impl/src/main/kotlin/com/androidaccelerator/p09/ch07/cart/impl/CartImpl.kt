package com.androidaccelerator.p09.ch07.cart.impl

import com.androidaccelerator.p09.ch07.cart.api.Cart
import com.androidaccelerator.p09.ch07.cart.api.CartRoute
import com.androidaccelerator.p09.ch07.cart.api.FeatureEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class InMemoryCart : Cart { // 👈 internal: outside of this module, the class doesn't exist
    private val items = MutableStateFlow<List<String>>(emptyList())
    override val count = items.map { it.size }
    override fun add(productId: String) = items.update { it + productId }
    fun names() = items.value
}

/** The only public door of this module. */
class CartFeature {
    private val real = InMemoryCart()
    val cart: Cart = real
    val entry: FeatureEntry = object : FeatureEntry {
        override val route = CartRoute
        override fun open() = "Cart: ${real.names().joinToString()}"
    }
}
