package com.androidaccelerator.p01.ch05.s8_cme

import java.util.concurrent.CopyOnWriteArrayList

fun buggyRemoveSoldOut(cart: MutableList<String>, soldOut: Set<String>) {
    for (item in cart) {
        if (item in soldOut) cart.remove(item)          // ❌ changes the list under the iterator
    }
}

fun removeSoldOut(cart: MutableList<String>, soldOut: Set<String>) {
    cart.removeAll { it in soldOut }                    // ✅ the list does the walking itself
}

class ScreenEvents {
    private val listeners = CopyOnWriteArrayList<(String) -> Unit>()

    fun add(listener: (String) -> Unit) { listeners += listener }
    fun remove(listener: (String) -> Unit) { listeners -= listener }
    fun send(event: String) = listeners.forEach { it(event) }       // walks over a snapshot
}
