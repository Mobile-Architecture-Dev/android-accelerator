package com.androidaccelerator.p01.ch04.upgrade

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

public class OrderTracker {
    public val status: StateFlow<OrderStatus>
        field = MutableStateFlow<OrderStatus>(OrderStatus.Preparing)

    public fun onUpdate(newStatus: OrderStatus) {
        status.value = newStatus
    }
}
