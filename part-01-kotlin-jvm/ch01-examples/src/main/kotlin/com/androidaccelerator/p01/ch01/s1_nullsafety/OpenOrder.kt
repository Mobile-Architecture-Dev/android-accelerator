package com.androidaccelerator.p01.ch01.s1_nullsafety

// ❌ Don't: crashes with no explanation
fun openOrderUnsafe(orderId: String?) = loadOrder(orderId!!)

// ✅ Do: the crash report explains itself
fun openOrder(orderId: String?) =
    loadOrder(requireNotNull(orderId) { "OrderScreen opened without an orderId" })

private fun loadOrder(orderId: String): String = "Order $orderId"
