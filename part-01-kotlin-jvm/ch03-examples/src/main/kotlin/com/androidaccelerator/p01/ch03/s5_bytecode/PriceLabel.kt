package com.androidaccelerator.p01.ch03.s5_bytecode

fun priceLabel(price: Int?, suffix: String = "EUR"): String {
    val value = price ?: return "Free"
    return "$value $suffix"
}

fun samePrice(a: Int?, b: Int?): Boolean = a == b
