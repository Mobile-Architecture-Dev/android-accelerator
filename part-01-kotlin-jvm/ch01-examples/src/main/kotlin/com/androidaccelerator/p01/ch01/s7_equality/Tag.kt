package com.androidaccelerator.p01.ch01.s7_equality

data class Tag(var label: String)

fun main() {
    val tag = Tag("sale")
    val tags = hashSetOf(tag)
    tag.label = "clearance"          // 👈 hash code changes, bucket doesn't
    println(tag in tags)             // false
    println(tags.size)               // 1
    println(tags.first() == tag)     // true
}
