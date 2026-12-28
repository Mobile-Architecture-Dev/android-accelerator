package com.androidaccelerator.p01.ch01.s1_nullsafety

open class BaseScreen {
    init { onSetup() }                         // 👈 runs before CartScreen's fields exist
    open fun onSetup() {}
}

class CartScreen : BaseScreen() {
    private val items: MutableList<String> = mutableListOf()
    override fun onSetup() { items.add("gift wrap") }   // 💥 NPE: items is null
}
