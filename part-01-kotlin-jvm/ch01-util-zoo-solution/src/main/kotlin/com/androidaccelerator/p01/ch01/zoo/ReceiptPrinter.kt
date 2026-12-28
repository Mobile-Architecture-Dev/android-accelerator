package com.androidaccelerator.p01.ch01.zoo

class ReceiptPrinter(private val currency: String, loadFooter: () -> String) {
    private val footer: String by lazy(loadFooter)             // 👈 first print only

    fun print(order: Order): String = buildString {
        appendLine("${order.id}: ${order.status.label}")
        appendLine(order.total.format(currency))
        append(footer)
    }
}
