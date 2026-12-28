package com.androidaccelerator.p01.ch01.s1_nullsafety

import com.google.gson.Gson

data class UserDto(val id: String, val name: String)

fun main() {
    val user = Gson().fromJson("""{"id":"7"}""", UserDto::class.java)
    println(user)               // UserDto(id=7, name=null)   👈 "impossible"
    println(user.name.length)   // 💥 NullPointerException
}
