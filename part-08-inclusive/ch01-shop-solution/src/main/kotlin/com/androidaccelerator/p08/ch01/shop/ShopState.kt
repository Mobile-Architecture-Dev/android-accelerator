package com.androidaccelerator.p08.ch01.shop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class Coffee(val id: Int, val name: String, val price: String, val soldOut: Boolean = false)

/** What the screen shows. Nothing to do here: the bugs are all in CoffeeShop.kt. */
class ShopState(val menu: List<Coffee> = MENU) {
    private val cart = mutableStateMapOf<Int, Int>()
    var message by mutableStateOf("Your cart is empty")
        private set

    fun count(coffee: Coffee) = cart[coffee.id] ?: 0

    fun add(coffee: Coffee) = change(coffee, +1)
    fun remove(coffee: Coffee) = change(coffee, -1)

    private fun change(coffee: Coffee, by: Int) {
        if (coffee.soldOut) return
        cart[coffee.id] = (count(coffee) + by).coerceAtLeast(0)
        val total = cart.values.sum()
        message = if (total == 0) "Your cart is empty" else "$total in the cart, last changed: ${coffee.name}"
    }
}

val MENU = listOf(
    Coffee(1, "Flat white", "$4.20"),
    Coffee(2, "Espresso", "$2.80"),
    Coffee(3, "Cold brew", "$4.90", soldOut = true),
)
