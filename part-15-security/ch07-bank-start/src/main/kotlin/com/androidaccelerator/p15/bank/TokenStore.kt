package com.androidaccelerator.p15.bank

import android.content.Context

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(token: String) = prefs.edit().putString("token", token).apply()
    fun read(): String? = prefs.getString("token", null)
}
