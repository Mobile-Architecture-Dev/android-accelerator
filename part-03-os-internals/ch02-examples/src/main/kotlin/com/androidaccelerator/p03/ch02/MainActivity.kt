package com.androidaccelerator.p03.ch02

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Choreographer
import android.widget.TextView

class MainActivity : Activity() {
    init { Launch.step("Activity constructor") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Launch.step("Activity.onCreate")
        setContentView(TextView(this).apply { text = "Hello, first frame"; setTextColor(Color.BLACK) })
    }

    override fun onStart() { super.onStart(); Launch.step("Activity.onStart") }

    override fun onResume() {
        super.onResume()
        Launch.step("Activity.onResume")
        // There's no window on the screen yet. The first frame comes after this method.
        Choreographer.getInstance().postFrameCallback { Launch.step("first frame") }
    }
}
