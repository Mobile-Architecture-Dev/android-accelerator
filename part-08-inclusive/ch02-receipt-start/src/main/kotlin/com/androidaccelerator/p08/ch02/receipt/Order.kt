package com.androidaccelerator.p08.ch02.receipt

import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId

data class Item(val name: String, val price: BigDecimal)

/** Everything comes from the server: the names, the currency, and the time zone of the café. */
data class Order(
    val customer: String,
    val items: List<Item>,
    val currency: String,
    val ready: Instant,
    val cafeZone: ZoneId,
    val cafePhone: String,
) {
    val total: BigDecimal get() = items.sumOf { it.price }
}

val DEMO = Order(
    customer = "Mia",
    items = listOf(Item("Flat white", BigDecimal("4.20")), Item("Espresso", BigDecimal("2.80"))),
    currency = "EUR",
    ready = Instant.parse("2026-12-29T14:05:00Z"),
    cafeZone = ZoneId.of("Europe/Warsaw"),
    cafePhone = "+48 22 555 01 23",
)
