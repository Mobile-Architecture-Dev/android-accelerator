package com.androidaccelerator.p02.ch04.s7_callback

fun interface PriceListener {
    fun onPrice(cents: Int)
}

/** A typical SDK with listeners. */
interface PriceSdk {
    fun register(listener: PriceListener)
    fun unregister(listener: PriceListener)
}
