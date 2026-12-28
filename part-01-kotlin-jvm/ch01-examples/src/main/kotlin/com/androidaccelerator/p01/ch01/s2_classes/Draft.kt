package com.androidaccelerator.p01.ch01.s2_classes

data class Draft(val title: String) {
    var wordCount: Int = 0                     // 👈 not in the constructor
}

fun main() {
    val a = Draft("Hello").apply { wordCount = 10 }
    val b = Draft("Hello").apply { wordCount = 999 }
    println(a == b)                            // true
    println(a)                                 // Draft(title=Hello)
}
