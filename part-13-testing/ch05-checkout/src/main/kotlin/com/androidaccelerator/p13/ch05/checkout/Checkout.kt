package com.androidaccelerator.p13.ch05.checkout

import com.androidaccelerator.p13.ch05.orders.Orders

class Checkout(private val orders: Orders) {
    /** Nobody wants the same book twice. */
    fun buy(book: String): Boolean {
        if (book in orders.all()) return false
        orders.add(book)
        return true
    }
}
