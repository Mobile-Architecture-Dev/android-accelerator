package com.androidaccelerator.p02.ch01.dashboard

data class Order(val id: Int, val productId: Int)
data class Dashboard(val userName: String, val products: List<String>)

/** An old SDK. Every call blocks its thread until the server has answered. */
interface ShopSdk {
    fun userName(): String
    fun orders(): List<Order>
    fun productName(id: Int): String
}
