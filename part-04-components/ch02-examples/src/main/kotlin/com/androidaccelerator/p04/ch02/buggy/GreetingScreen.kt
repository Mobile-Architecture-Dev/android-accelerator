package com.androidaccelerator.p04.ch02.buggy

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.androidaccelerator.p04.ch02.R

/** The manifest says: "I'll take care of dark mode". Nobody does. */
class GreetingScreen : ComponentActivity() {
    private lateinit var title: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("Survival", "greeting: onCreate")
        title = TextView(this).apply { setText(R.string.greeting) }
        setContentView(title)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.i("Survival", "greeting: on the screen \"${title.text}\", in the resources \"${getString(R.string.greeting)}\"")
    }
}
