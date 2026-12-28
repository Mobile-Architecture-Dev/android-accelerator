package com.androidaccelerator.p02.ch05.s2_state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CartState(val items: List<String> = emptyList(), val isLoading: Boolean = false)

class Cart {
    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state.asStateFlow()     // read-only for everybody else

    fun add(item: String) = _state.update { it.copy(items = it.items + item) }
}

/** The list is changed in place. The StateFlow compares it with itself, and stays quiet. */
class SilentCart {
    private val items = mutableListOf<String>()
    private val _state = MutableStateFlow<List<String>>(items)
    val state: StateFlow<List<String>> = _state.asStateFlow()

    fun add(item: String) {
        items += item
        _state.value = items
    }
}
