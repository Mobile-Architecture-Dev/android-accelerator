package com.androidaccelerator.p09.ch01.direction.domain

/** The rule belongs to us, so the interface does too. It speaks our language, and not that of a database. */
fun interface PriceList { fun centsFor(product: String): Int? }

class Checkout(private val prices: PriceList) {
    fun total(products: List<String>): Int {
        val sum = products.sumOf { prices.centsFor(it) ?: error("No price for $it") }
        return if (sum >= 5_000) sum - sum / 10 else sum // 👈 the business rule: 10 percent off from 50 euros
    }
}
