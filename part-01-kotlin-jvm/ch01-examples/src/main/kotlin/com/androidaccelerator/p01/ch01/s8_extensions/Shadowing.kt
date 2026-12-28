package com.androidaccelerator.p01.ch01.s8_extensions

class Connection {
    fun close() = "member"
}

fun Connection.close() = "extension"              // ⚠️ warning: shadowed by a member
fun Connection.close(reason: String) = "extension: $reason"

fun main() {
    println(Connection().close())                 // member
    println(Connection().close("timeout"))        // extension: timeout
}
