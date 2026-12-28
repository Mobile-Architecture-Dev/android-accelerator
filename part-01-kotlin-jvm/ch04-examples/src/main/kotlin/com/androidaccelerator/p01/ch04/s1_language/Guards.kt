package com.androidaccelerator.p01.ch04.s1_language

sealed interface PaymentState {
    data object Processing : PaymentState
    data class Paid(val receiptId: String) : PaymentState
    data class Failed(val code: Int, val attempts: Int) : PaymentState
}

fun messageFor(state: PaymentState): String = when (state) {
    PaymentState.Processing -> "Hold on…"
    is PaymentState.Paid -> "Paid. Receipt ${state.receiptId}"
    is PaymentState.Failed if state.attempts >= 3 -> "Let's try another card"
    is PaymentState.Failed if state.code == 402 -> "Your bank said no"
    is PaymentState.Failed -> "Something went wrong. Try again?"
}
