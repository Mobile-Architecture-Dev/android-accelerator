package com.androidaccelerator.p09.ch04.god.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidaccelerator.p09.ch04.god.data.OrdersRepository
import com.androidaccelerator.p09.ch04.god.domain.Order
import com.androidaccelerator.p09.ch04.god.domain.OrderState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OrdersUiState(val lines: List<String> = emptyList(), val message: String = "Loading…")

class OrdersViewModel(private val repository: OrdersRepository) : ViewModel() {
    private val message = MutableStateFlow("")
    val state: StateFlow<OrdersUiState> = combine(repository.orders, message) { orders, text -> OrdersUiState(orders.map { it.toLine() }, text) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrdersUiState())

    init { refresh() } // 👈 once per ViewModel, and not once per view

    fun refresh() {
        viewModelScope.launch {
            message.value = "Loading…"
            message.value = if (repository.refresh()) "" else "You're offline"
        }
    }
}

internal fun Order.toLine(): String {
    val words = when (state) { OrderState.OnItsWay -> "on its way"; OrderState.Delivered -> "delivered"; OrderState.Unknown -> "ask us" }
    return "%s, %d.%02d EUR, %s".format(item, cents / 100, cents % 100, words)
}
