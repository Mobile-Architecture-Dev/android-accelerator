package com.androidaccelerator.p06.ch11.cart

/** The same screen with one bug each. A good test finds it. */
val brokenCarts: Map<String, Cart> = mapOf(
    "goes below zero" to { CartScreen(it, min = -5) },
    "sells empty carts" to { CartScreen(it, checkEmpty = false) },
    "Undo stays for too long" to { CartScreen(it, undoMs = 30_000) },
    "Undo is gone at once" to { CartScreen(it, undoMs = 200) },
    "a button without a name" to { CartScreen(it, label = "") },
)
