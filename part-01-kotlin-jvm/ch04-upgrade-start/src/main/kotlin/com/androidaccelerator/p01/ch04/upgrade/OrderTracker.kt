package com.androidaccelerator.p01.ch04.upgrade

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OrderTracker {
    private val _status = MutableStateFlow<OrderStatus>(OrderStatus.Preparing)
    val status: StateFlow<OrderStatus> = _status.asStateFlow()

    fun onUpdate(newStatus: OrderStatus) {
        _status.value = newStatus
    }
}
