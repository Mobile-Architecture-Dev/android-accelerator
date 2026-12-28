package com.androidaccelerator.p03.ch06.buggy

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

object Session {
    lateinit var userName: String        // set by the login screen
}

class ProfileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = "Hello, ${Session.userName}" })
    }
}
