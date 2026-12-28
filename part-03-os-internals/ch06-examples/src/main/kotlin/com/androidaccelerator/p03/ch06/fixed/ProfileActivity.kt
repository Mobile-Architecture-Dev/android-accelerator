package com.androidaccelerator.p03.ch06.fixed

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.widget.TextView
import androidx.core.content.edit

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    var userName: String?
        get() = prefs.getString("userName", null)
        set(value) = prefs.edit { putString("userName", value) }
}

class ProfileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userName = SessionStore(this).userName ?: return finish()      // back to the login screen
        setContentView(TextView(this).apply { text = "Hello, $userName" })
    }
}
