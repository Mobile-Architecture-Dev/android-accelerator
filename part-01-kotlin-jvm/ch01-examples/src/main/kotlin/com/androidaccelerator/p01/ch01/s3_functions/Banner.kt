package com.androidaccelerator.p01.ch01.s3_functions

fun showBanner(
    text: String,
    durationMs: Long = 3_000,
    isError: Boolean = false,
    onDismiss: () -> Unit = {},
) { println("$text for $durationMs ms, error=$isError"); onDismiss() }

fun demo() {
    showBanner("Saved")
    showBanner("Payment failed", isError = true)     // 👈 skip the middle one by name
    showBanner("Undo?", durationMs = 8_000) { println("dismissed") }
}
