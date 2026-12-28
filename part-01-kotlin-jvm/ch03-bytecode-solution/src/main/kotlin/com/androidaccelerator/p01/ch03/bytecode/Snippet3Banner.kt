package com.androidaccelerator.p01.ch03.bytecode

fun showBanner(text: String, durationMs: Long = 3_000, isError: Boolean = false): String =
    "$text for $durationMs ms, error=$isError"

fun showPaymentError(): String = showBanner("Payment failed", isError = true)
