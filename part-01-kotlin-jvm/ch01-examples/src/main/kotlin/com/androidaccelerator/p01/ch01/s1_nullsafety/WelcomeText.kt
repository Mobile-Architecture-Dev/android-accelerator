package com.androidaccelerator.p01.ch01.s1_nullsafety

data class Session(val userId: String, val email: String?)

fun welcomeText(session: Session?): String {
    val current = session ?: return "Please sign in"      // 👈 handled once
    val name = current.email?.substringBefore('@') ?: "friend"
    return "Welcome back, $name"
}
