package com.androidaccelerator.p01.ch06.s2_references

import java.lang.ref.WeakReference

fun interface PriceListener { fun onPrice(cents: Int) }

/** Holds its listeners weakly, "so that nobody can leak". */
class PriceFeed {
    private val listeners = mutableListOf<WeakReference<PriceListener>>()
    fun addListener(listener: PriceListener) { listeners += WeakReference(listener) }
    fun publish(cents: Int) = listeners.forEach { it.get()?.onPrice(cents) }
}

class BuggyPriceScreen(feed: PriceFeed) {
    var shown = 0
    init {
        feed.addListener { cents -> shown = cents }     // nobody else holds this lambda
    }
}

class PriceScreen(feed: PriceFeed) {
    var shown = 0
    private val listener = PriceListener { cents -> shown = cents }     // lives as long as the screen
    init { feed.addListener(listener) }
}
