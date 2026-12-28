package com.androidaccelerator.p01.ch01.s5_sequences

fun main() {
    val numbers = listOf(1, 2, 3, 4, 5, 6)
    numbers.filter { print("f$it "); it % 2 == 0 }
        .map { print("m$it "); it * it }.first()
    println()
    numbers.asSequence().filter { print("f$it "); it % 2 == 0 }
        .map { print("m$it "); it * it }.first()
}
