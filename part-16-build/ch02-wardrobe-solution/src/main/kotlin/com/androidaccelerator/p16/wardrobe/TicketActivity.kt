package com.androidaccelerator.p16.wardrobe

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class TicketActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = menuEntries().joinToString("\n") })
    }
}
