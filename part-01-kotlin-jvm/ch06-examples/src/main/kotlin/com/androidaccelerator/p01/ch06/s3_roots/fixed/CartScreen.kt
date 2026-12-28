package com.androidaccelerator.p01.ch06.s3_roots.fixed

import com.androidaccelerator.p01.ch06.s3_roots.CartEvents

class CartScreen {
    var redraws = 0
    private val onCartChanged: () -> Unit = { redraws++ }     // one object, used twice

    fun onStart() = CartEvents.add(onCartChanged)
    fun onStop() = CartEvents.remove(onCartChanged)
}
