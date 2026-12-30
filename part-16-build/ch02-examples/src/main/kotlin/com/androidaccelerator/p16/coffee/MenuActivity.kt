package com.androidaccelerator.p16.coffee

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MenuActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val label = assets.open("build-label.txt").bufferedReader().use { it.readText() }
        setContentView(TextView(this).apply { text = "${greeting()}\n${BuildConfig.CUPS_PER_DAY} cups\n${BuildConfig.SERVER}\n$label" })
    }
}
