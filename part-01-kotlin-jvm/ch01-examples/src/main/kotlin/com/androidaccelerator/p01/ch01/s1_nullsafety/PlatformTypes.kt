package com.androidaccelerator.p01.ch01.s1_nullsafety

fun show(profile: LegacyProfile) {
    val risky = profile.nickname               // type is String! (no warning)
    val safe: String? = profile.nickname       // ✅ you wrote the label yourself
    println(safe?.length ?: 0)
    println(risky.length)                      // 💥 NPE here
}
