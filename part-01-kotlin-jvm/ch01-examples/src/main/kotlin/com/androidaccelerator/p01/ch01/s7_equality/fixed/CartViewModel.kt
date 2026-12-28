package com.androidaccelerator.p01.ch01.s7_equality.fixed

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CartUiState(val items: List<String> = emptyList())   // 👈 read-only

class CartViewModel : ViewModel() {
    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state.asStateFlow()

    fun add(item: String) {
        _state.update { it.copy(items = it.items + item) }          // 👈 a NEW list
    }
}
