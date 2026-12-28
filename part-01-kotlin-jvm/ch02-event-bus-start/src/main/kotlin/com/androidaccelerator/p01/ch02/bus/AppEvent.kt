package com.androidaccelerator.p01.ch02.bus

interface AppEvent { val name: String }

sealed interface OrderEvent : AppEvent { val orderId: String }

data class OrderPlaced(override val orderId: String) : OrderEvent {
    override val name get() = "order_placed"
}

data class OrderPaid(override val orderId: String, val minorUnits: Long) : OrderEvent {
    override val name get() = "order_paid"
}

data class ScreenViewed(val screen: String) : AppEvent {
    override val name get() = "screen_viewed"
}
