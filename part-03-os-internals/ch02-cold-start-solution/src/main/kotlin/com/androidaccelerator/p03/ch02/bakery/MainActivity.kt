package com.androidaccelerator.p03.ch02.bakery

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as BakeryApp
        val text = TextView(this).apply { textSize = 32f; text = "Opening..." }
        setContentView(text)
        app.whenMenuIsReady { dishes ->
            if (isDestroyed) return@whenMenuIsReady
            text.text = dishes.joinToString("\n")
            reportFullyDrawn()
            app.startTheRest()
        }
    }
}
