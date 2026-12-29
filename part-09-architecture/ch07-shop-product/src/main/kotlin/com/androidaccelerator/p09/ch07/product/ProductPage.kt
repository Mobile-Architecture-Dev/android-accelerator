package com.androidaccelerator.p09.ch07.product

import com.androidaccelerator.p09.ch07.cart.api.Cart
import com.androidaccelerator.p09.ch07.cart.api.CartRoute

/** Sells, and sends people to the cart. How the cart works, it doesn't know. */
class ProductPage(private val cart: Cart, private val navigate: (Any) -> Unit) {
    fun buy(id: String) { cart.add(id); navigate(CartRoute) }
}
