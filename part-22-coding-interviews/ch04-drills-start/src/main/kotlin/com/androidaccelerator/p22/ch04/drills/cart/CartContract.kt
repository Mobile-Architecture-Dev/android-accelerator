package com.androidaccelerator.p22.ch04.drills.cart

import kotlinx.coroutines.delay

data class Item(val id: String, val name: String, val cents: Long)

sealed interface Coupon {
    val code: String
    data class Percent(override val code: String, val percent: Int) : Coupon
    data class Off(override val code: String, val cents: Long, val minimum: Long) : Coupon

    /** The change in the middle of the round: with three things or more, the cheapest one is free. */
    data class CheapestFree(override val code: String) : Coupon
}

interface CouponApi { suspend fun find(code: String): Coupon? }

data class Line(val item: Item, val count: Int)
data class Bill(val subtotal: Long, val discount: Long) { val total get() = subtotal - discount }
data class CartState(val lines: List<Line>, val bill: Bill, val code: String = "", val message: String? = null)

val shelf = listOf(Item("tea", "Tea", 450), Item("lamp", "Lamp", 2999), Item("mug", "Mug", 899))

class FakeCouponApi : CouponApi {
    private val coupons = listOf(Coupon.Percent("TEN", 10), Coupon.Off("FIVE", 500, 2000), Coupon.CheapestFree("THREE"))
    override suspend fun find(code: String): Coupon? { delay(500); return coupons.find { it.code == code } }
}
