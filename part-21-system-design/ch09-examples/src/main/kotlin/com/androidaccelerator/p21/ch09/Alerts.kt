package com.androidaccelerator.p21.ch09

enum class Crossing { ABOVE, BELOW }

/** An alert rings once when the price crosses the line. Not with each tick above it. */
class PriceAlert(private val limitCents: Long, private val direction: Crossing, private val calmCents: Long) {
    private var armed = true

    fun onPrice(cents: Long): Boolean {
        val distance = if (direction == Crossing.ABOVE) cents - limitCents else limitCents - cents
        if (armed && distance >= 0) {
            armed = false
            return true
        }
        if (distance < -calmCents) armed = true
        return false
    }
}

/** What the user agreed to, and what the server may do with it. */
data class Order(val key: String, val symbol: String, val shares: Int, val shownCents: Long, val maxSlipPercent: Int)

fun Order.stillFair(nowCents: Long): Boolean = nowCents <= shownCents * (100 + maxSlipPercent) / 100
