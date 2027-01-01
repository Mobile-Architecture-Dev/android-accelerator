package com.androidaccelerator.p18.ch05.app

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = city("""{"id":"7","city":"Oslo"}""") })
    }
}
