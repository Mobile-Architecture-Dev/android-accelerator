package com.androidaccelerator.p03.ch06

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("Process", "onCreate, saved state: ${savedInstanceState != null}")
        setContentView(TextView(this).apply { text = lastDeaths(this@MainActivity).joinToString("\n\n") })
    }

    override fun onStop() { super.onStop(); Log.i("Process", "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.i("Process", "onDestroy") }
}
