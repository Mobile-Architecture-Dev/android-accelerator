package com.androidaccelerator.p21.ch07

data class Line(val product: String, val count: Int)
data class Offer(val cents: Long, val inStock: Int)
data class Change(val product: String, val text: String)

/** Two phones, one cart. For a cart, "both" is better than "the last one wins". */
fun merge(base: Map<String, Int>, mine: Map<String, Int>, theirs: Map<String, Int>): Map<String, Int> =
    (mine.keys + theirs.keys).associateWith { product ->
        val before = base[product] ?: 0
        val myChange = (mine[product] ?: 0) - before
        ((theirs[product] ?: 0) + myChange).coerceAtLeast(0)
    }.filterValues { it > 0 }

/** Before paying, the server calculates again. The user hears what's different, and agrees. */
fun changes(lines: List<Line>, shown: Map<String, Long>, now: Map<String, Offer>): List<Change> =
    lines.mapNotNull { line ->
        val offer = now[line.product]
        when {
            offer == null || offer.inStock == 0 -> Change(line.product, "no longer available")
            offer.inStock < line.count -> Change(line.product, "only ${offer.inStock} left")
            offer.cents != shown[line.product] -> Change(line.product, "the price has changed")
            else -> null
        }
    }
