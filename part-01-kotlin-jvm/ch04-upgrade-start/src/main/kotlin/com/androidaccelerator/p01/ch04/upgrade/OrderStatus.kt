package com.androidaccelerator.p01.ch04.upgrade

sealed interface OrderStatus {
    data object Preparing : OrderStatus
    data class Shipped(val daysLeft: Int) : OrderStatus
    data class Delivered(val signedBy: String?) : OrderStatus
    data class Returned(val refundCents: Long) : OrderStatus    // added last month
}

fun statusText(status: OrderStatus): String {
    return when (status) {
        is OrderStatus.Preparing -> "We're packing your order"
        is OrderStatus.Shipped -> {
            if (status.daysLeft <= 0) {
                "Arriving today"
            } else {
                "Arriving in ${status.daysLeft} days"
            }
        }
        is OrderStatus.Delivered -> {
            if (status.signedBy != null) {
                "Delivered to ${status.signedBy}"
            } else {
                "Delivered"
            }
        }
        else -> "Unknown status"
    }
}
