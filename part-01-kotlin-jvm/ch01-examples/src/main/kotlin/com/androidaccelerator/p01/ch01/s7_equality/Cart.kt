package com.androidaccelerator.p01.ch01.s7_equality

data class Cart(val id: String, val items: MutableList<String>)

fun main() {
    val original = Cart("1", mutableListOf("tea"))
    val duplicate = original.copy(id = "2")
    duplicate.items += "mug"
    println(original.items)                          // [tea, mug]
    println(original.items === duplicate.items)      // true
}
