package com.androidaccelerator.p10.ch06.prefs

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.content.edit

/**
 * How long does the main thread stand still right after onStop?
 * adb shell am start -n …/.PrefsActivity --ei kilobytes 4000 --ei files 5   → press Home → adb logcat -s PREFS
 */
class PrefsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val kilobytes = intent.getIntExtra("kilobytes", 0)
        repeat(intent.getIntExtra("files", 1)) { file ->
            getSharedPreferences("big$file", MODE_PRIVATE).edit(commit = true) {
                repeat(kilobytes) { putString("key$it", "x".repeat(1_000)) } // somebody has "cached" JSON in here
            }
        }
    }

    override fun onStop() {
        super.onStop()
        val start = SystemClock.uptimeMillis()
        repeat(intent.getIntExtra("files", 1)) { file ->
            getSharedPreferences("big$file", MODE_PRIVATE).edit { putLong("last_seen", start) } // apply(): one tiny value
        }
        val applied = SystemClock.uptimeMillis() - start
        Handler(Looper.getMainLooper()).postAtFrontOfQueue { // 👈 the next thing the main thread gets to do
            Log.i("PREFS", "apply() took $applied ms, and then the main thread stood still for ${SystemClock.uptimeMillis() - start - applied} ms")
        }
    }
}
