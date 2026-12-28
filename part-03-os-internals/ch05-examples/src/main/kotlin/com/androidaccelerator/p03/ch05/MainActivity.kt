package com.androidaccelerator.p03.ch05

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dex = dexFiles(File(applicationInfo.sourceDir))
        setContentView(TextView(this).apply { text = dex.entries.joinToString("\n") })
    }
}
