package com.androidaccelerator.p09.ch07.cart.api

import kotlinx.coroutines.flow.Flow

/** All that other features may know about the cart. Small, dull, and rarely changed. */
interface Cart {
    val count: Flow<Int>
    fun add(productId: String)
}

/** The way to the cart, without saying which screen that is. */
data object CartRoute

/** Every feature hands in its entry. Only the app knows all of them. */
interface FeatureEntry { val route: Any; fun open(): String }
