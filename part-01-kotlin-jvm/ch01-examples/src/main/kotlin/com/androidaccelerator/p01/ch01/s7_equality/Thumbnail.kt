package com.androidaccelerator.p01.ch01.s7_equality

data class Thumbnail(val id: Int, val bytes: ByteArray)

fun main() {
    val a = Thumbnail(1, byteArrayOf(1, 2, 3))
    val b = Thumbnail(1, byteArrayOf(1, 2, 3))
    println(a == b)                                  // false 😱
    println(a.bytes.contentEquals(b.bytes))          // true
}
