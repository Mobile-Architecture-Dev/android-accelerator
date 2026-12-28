package com.androidaccelerator.p03.ch02.bakery

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = TextView(this).apply { textSize = 32f }
        setContentView(text)
        text.text = (application as BakeryApp).menu.joinToString("\n")
        reportFullyDrawn()
    }
}
