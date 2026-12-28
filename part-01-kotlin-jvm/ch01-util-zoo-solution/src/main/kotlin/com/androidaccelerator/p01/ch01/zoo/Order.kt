package com.androidaccelerator.p01.ch01.zoo

enum class OrderStatus(val code: Int, val label: String) {
    PLACED(0, "Order placed"),
    SHIPPED(1, "On its way"),
    DELIVERED(2, "Delivered");

    val isOpen: Boolean get() = this != DELIVERED

    companion object {
        fun fromCode(code: Int): OrderStatus? = entries.firstOrNull { it.code == code }
    }
}

@JvmInline
value class Money(val minorUnits: Long) : Comparable<Money> {
    override fun compareTo(other: Money) = minorUnits.compareTo(other.minorUnits)
}

data class Order(val id: String, val email: String?, val status: OrderStatus, val total: Money)
