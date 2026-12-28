package com.androidaccelerator.p02.ch05.checkout

data class Message(val id: Long, val text: String)

data class CheckoutState(
    val totalCents: Int? = null,
    val message: Message? = null,            // the one to show now
)
