package com.androidaccelerator.p01.ch04.s1_language

enum class Role { ADMIN, MEMBER, GUEST }

fun dailyUploads(role: Role): Int {
    if (role == Role.ADMIN) return Int.MAX_VALUE
    return when (role) {
        Role.MEMBER -> 50
        Role.GUEST -> 3
    }
}
