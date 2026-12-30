package com.androidaccelerator.p13.ch01

interface Stock {
    fun count(flower: String): Int
    fun counts(flowers: Set<String>): Map<String, Int>
    fun take(flower: String, pieces: Int)
}

fun interface Mailer {
    fun send(to: String, text: String)
}

interface FlowerShop {
    /** False if something's missing. Then nothing is taken, and no mail is sent. */
    fun order(bouquet: Map<String, Int>, customer: String): Boolean
}

/** Asks for every flower separately. */
class FirstShop(private val stock: Stock, private val mailer: Mailer) : FlowerShop {
    override fun order(bouquet: Map<String, Int>, customer: String): Boolean {
        if (bouquet.any { (flower, pieces) -> stock.count(flower) < pieces }) return false
        bouquet.forEach { (flower, pieces) -> stock.take(flower, pieces) }
        mailer.send(customer, "Your bouquet with ${bouquet.values.sum()} flowers is ready")
        return true
    }
}

/** The same behavior, but it asks only once. Somebody made it faster. */
class FasterShop(private val stock: Stock, private val mailer: Mailer) : FlowerShop {
    override fun order(bouquet: Map<String, Int>, customer: String): Boolean {
        val counts = stock.counts(bouquet.keys) // 👈 the only difference
        if (bouquet.any { (flower, pieces) -> (counts[flower] ?: 0) < pieces }) return false
        bouquet.forEach { (flower, pieces) -> stock.take(flower, pieces) }
        mailer.send(customer, "Your bouquet with ${bouquet.values.sum()} flowers is ready")
        return true
    }
}

/** With a bug: it takes one flower too few, so the stock is wrong in the evening. */
class SloppyShop(private val stock: Stock, private val mailer: Mailer) : FlowerShop {
    override fun order(bouquet: Map<String, Int>, customer: String): Boolean {
        if (bouquet.any { (flower, pieces) -> stock.count(flower) < pieces }) return false
        bouquet.forEach { (flower, pieces) -> stock.take(flower, pieces - 1) }
        mailer.send(customer, "Your bouquet with ${bouquet.values.sum()} flowers is ready")
        return true
    }
}
