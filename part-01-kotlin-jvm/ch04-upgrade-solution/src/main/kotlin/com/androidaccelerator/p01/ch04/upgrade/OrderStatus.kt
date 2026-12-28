package com.androidaccelerator.p01.ch04.upgrade

public sealed interface OrderStatus {
    public data object Preparing : OrderStatus
    public data class Shipped(val daysLeft: Int) : OrderStatus
    public data class Delivered(val signedBy: String?) : OrderStatus
    public data class Returned(val refundCents: Long) : OrderStatus
}

public fun statusText(status: OrderStatus): String = when (status) {
    OrderStatus.Preparing -> "We're packing your order"
    is OrderStatus.Shipped if status.daysLeft <= 0 -> "Arriving today"
    is OrderStatus.Shipped -> "Arriving in ${status.daysLeft} days"
    is OrderStatus.Delivered if status.signedBy != null -> "Delivered to ${status.signedBy}"
    is OrderStatus.Delivered -> "Delivered"
    is OrderStatus.Returned -> "Returned. Your refund is on its way"
}
