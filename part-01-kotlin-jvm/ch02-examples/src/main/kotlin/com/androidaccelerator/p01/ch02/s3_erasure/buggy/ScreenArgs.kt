package com.androidaccelerator.p01.ch02.s3_erasure.buggy

class ScreenArgs(private val values: Map<String, Any?>) {
    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String): T? = values[key] as T?
}

fun firstOrderLabel(args: ScreenArgs): String {
    val ids: List<String> = args.get("orderIds") ?: return "No orders"
    return "Order " + ids.first().uppercase()
}
