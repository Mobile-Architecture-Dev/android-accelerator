package com.androidaccelerator.p03.ch07

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lines = listOf(
            getString(R.string.greeting) + "  (0x%08x)".format(R.string.greeting),
            boardingPass().toString(),
            runCatching { "Bags checked in: ${Baggage().checkIn()}" }.getOrElse { "No bags: $it" },
        )
        lines.forEach { Log.i("BoardingPass", it) }
        setContentView(TextView(this).apply { text = lines.joinToString("\n\n"); setPadding(48, 200, 48, 48) })
    }
}
