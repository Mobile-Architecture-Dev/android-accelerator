package com.androidaccelerator.p02.ch03.s2_statemachine

interface Shop {
    suspend fun login(): String
    suspend fun price(user: String, items: Int): Int
    suspend fun pay(user: String, cents: Int): String
}

/** Three suspension points. */
suspend fun checkout(shop: Shop, items: Int): String {
    val user = shop.login()
    val cents = shop.price(user, items)
    val id = shop.pay(user, cents)
    return "$user paid $cents ($id)"
}
