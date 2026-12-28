package com.androidaccelerator.p01.ch01.s7_equality.buggy

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CartUiState(val items: MutableList<String> = mutableListOf())

class CartViewModel : ViewModel() {
    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state.asStateFlow()

    fun add(item: String) {
        _state.value.items += item
        _state.value = _state.value.copy()       // "new object, so it will emit"
    }
}
