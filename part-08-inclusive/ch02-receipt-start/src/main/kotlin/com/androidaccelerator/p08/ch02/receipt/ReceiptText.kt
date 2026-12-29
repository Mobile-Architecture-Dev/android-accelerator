package com.androidaccelerator.p08.ch02.receipt

import android.content.res.Resources
import java.math.BigDecimal
import java.time.format.DateTimeFormatter

/** All the words on the receipt. Reads well, as long as you're American. */
class ReceiptText(private val resources: Resources) {
    fun title() = "Your order"

    fun thanks(order: Order) =
        "Thank you for your " + order.items.size + " coffee" + (if (order.items.size == 1) "" else "s") + ", " + order.customer + "!"

    fun price(amount: BigDecimal, currency: String) = "$" + String.format("%.2f", amount)

    fun total(order: Order) = "Total: " + price(order.total, order.currency)

    fun ready(order: Order) =
        "Ready: " + DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a").withZone(java.time.ZoneId.systemDefault()).format(order.ready)

    fun call(order: Order) = "Call the café: " + order.cafePhone

    /** Goes into the JSON for the payment. */
    fun priceForServer(amount: BigDecimal) = String.format("%.2f", amount)
}
