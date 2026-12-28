package com.androidaccelerator.p01.ch06.s3_roots.buggy

import com.androidaccelerator.p01.ch06.s3_roots.CartEvents

class CartScreen {
    var redraws = 0

    fun onStart() = CartEvents.add { redraws++ }     // the lambda captures `this`
    fun onStop() = CartEvents.remove { redraws++ }   // a different lambda: removes nothing
}
