package com.androidaccelerator.p01.ch04.s2_context.buggy

class ShoppingCart {
    val items: List<String>
        field = mutableListOf()

    fun add(item: String) { items.add(item) }
}
