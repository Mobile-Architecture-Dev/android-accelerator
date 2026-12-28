package com.androidaccelerator.p01.ch01.s3_functions

fun String.initials(): String =
    trim().split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

fun List<Int>.averageOrZero(): Double = if (isEmpty()) 0.0 else average()
