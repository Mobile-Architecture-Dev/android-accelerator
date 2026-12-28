package com.androidaccelerator.p01.ch03.s1_functions

fun isLong(word: String): Boolean = word.length > 5

val byLambda: (String) -> Boolean = { word -> word.length > 5 }
val byReference: (String) -> Boolean = ::isLong

val greeting: StringBuilder.(String) -> Unit = { name ->
    append("Hello, ").append(name)                  // 👈 `this` is the StringBuilder
}

fun greet(name: String): String = StringBuilder().apply { greeting(name) }.toString()
