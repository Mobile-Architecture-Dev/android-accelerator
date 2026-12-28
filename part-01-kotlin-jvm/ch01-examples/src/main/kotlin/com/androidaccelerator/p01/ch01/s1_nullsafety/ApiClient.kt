package com.androidaccelerator.p01.ch01.s1_nullsafety

class ApiClient {
    var token: String? = null

    fun authHeader(): String? {
        val current = token ?: return null    // 👈 one read, one check
        return "Bearer $current"
    }
}
