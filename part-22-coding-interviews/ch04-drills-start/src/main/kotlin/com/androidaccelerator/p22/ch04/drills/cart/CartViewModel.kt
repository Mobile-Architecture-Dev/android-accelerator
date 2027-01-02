package com.androidaccelerator.p22.ch04.drills.cart

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Drill 2, 45 minutes. A shelf with products, a cart, and one coupon.
 * - Change the number of each product. Subtotal, discount, and total are always right. In cents.
 * - Enter a coupon: percent, or an amount from a minimum on. Unknown codes get a message.
 * - A discount is rounded down to whole cents, and never larger than the subtotal.
 * - Cart and coupon stay after rotation and process death.
 * - After 30 minutes: "Marketing wants a third kind. With three things or more, the cheapest one is free."
 */
class CartViewModel(private val shelf: List<Item>, private val api: CouponApi, private val saved: SavedStateHandle) : ViewModel() {
    val state: StateFlow<CartState> = MutableStateFlow(CartState(shelf.map { Line(it, 0) }, Bill(0, 0)))

    fun onAdd(id: String) { /* TODO */ }
    fun onRemove(id: String) { /* TODO */ }
    fun onCode(code: String) { /* TODO */ }
}

fun discount(lines: List<Line>, coupon: Coupon?): Long = 0 // TODO
