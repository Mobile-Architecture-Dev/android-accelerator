package com.androidaccelerator.p01.ch04.s2_context.fixed

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class ShoppingCart {
    val items: StateFlow<List<String>>
        field = MutableStateFlow(emptyList<String>())

    fun add(item: String) { items.update { it + item } }     // 👈 a new list each time
}
