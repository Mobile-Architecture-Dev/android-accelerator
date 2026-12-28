package com.androidaccelerator.p01.ch03.s3_inline

fun firstNegative(numbers: List<Int>): Int? {
    numbers.forEach { if (it < 0) return it }           // 👈 returns from firstNegative
    return null
}

fun countNonNegative(numbers: List<Int>): Int {
    var count = 0
    numbers.forEach {
        if (it < 0) return@forEach                      // only skips this element
        count++
    }
    return count
}
