package com.androidaccelerator.p01.ch01.s2_classes

sealed interface OrdersUiState {
    data object Loading : OrdersUiState
    data object Empty : OrdersUiState
    data class Content(val orders: List<String>, val isRefreshing: Boolean) : OrdersUiState
    data class Error(val message: String, val canRetry: Boolean) : OrdersUiState
}

fun title(state: OrdersUiState): String = when (state) {   // 👈 no else needed
    OrdersUiState.Loading -> "Loading…"
    OrdersUiState.Empty -> "No orders yet"
    is OrdersUiState.Content -> "${state.orders.size} orders"
    is OrdersUiState.Error -> state.message
}
