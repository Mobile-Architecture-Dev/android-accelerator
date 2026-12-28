package com.androidaccelerator.p03.ch08

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = listOf(badges(), "dataDir ${rightsOf(dataDir)}", "diary ${rightsOf(diaryFile())}").joinToString("\n")
        Log.i("Sandbox", text)
        setContentView(TextView(this).apply { this.text = text; setPadding(48, 200, 48, 48) })
    }
}
