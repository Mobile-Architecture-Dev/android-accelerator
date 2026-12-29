package com.androidaccelerator.p09.ch07.app

import com.androidaccelerator.p09.ch07.cart.api.FeatureEntry
import com.androidaccelerator.p09.ch07.cart.impl.CartFeature
import com.androidaccelerator.p09.ch07.product.ProductPage

/** The only module that knows everyone. With Hilt, this is where the graph comes together. */
class App {
    private val cartFeature = CartFeature()
    private val entries: Map<Any, FeatureEntry> = listOf(cartFeature.entry).associateBy { it.route }
    var screen = "Home"
        private set

    val badge = cartFeature.cart.count
    val product = ProductPage(cartFeature.cart, ::navigate)
    private fun navigate(route: Any) { screen = entries[route]?.open() ?: "Not in this app: $route" }
}
