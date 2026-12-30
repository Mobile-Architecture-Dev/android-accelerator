package com.androidaccelerator.p15.ch05

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.TextView

/** 🐛 "After the login, go on to wherever they wanted to go." */
class FriendlyDoorActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val next = intent.getParcelableExtra("next", Intent::class.java)
            ?: intent.getStringExtra("next_text")?.let { Intent.parseUri(it, Intent.URI_INTENT_SCHEME) } // 🐛 The same door, as text.
        if (intent.getBooleanExtra("opt_out", false)) next?.removeLaunchSecurityProtection() // 🐛🐛 Never do this.
        try { next?.let(::startActivity) } catch (e: SecurityException) { Log.i("P15", "the system said no: $e") }
        finish()
    }
}

/** Not exported. Only our own app may open it. */
class SafeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        window.setHideOverlayWindows(true)
        Log.i("P15", "the safe is open, launched from: $launchedFromPackage")
        setContentView(TextView(this).apply {
            text = "PIN of the safe: 4711"; textSize = 32f
            filterTouchesWhenObscured = true
            setAccessibilityDataSensitive(View.ACCESSIBILITY_DATA_SENSITIVE_YES)
        })
    }
}
