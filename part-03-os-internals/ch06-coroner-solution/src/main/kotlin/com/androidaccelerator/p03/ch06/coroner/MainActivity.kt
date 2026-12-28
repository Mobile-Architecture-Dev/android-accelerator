package com.androidaccelerator.p03.ch06.coroner

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { textSize = 24f; text = (application as CoronerApp).arrivals.joinToString("\n") })
    }
}
