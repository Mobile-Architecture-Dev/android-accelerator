package com.androidaccelerator.p07.ch02

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 36) {
            // Only watches. Doesn't consume anything, so the preview of the home screen still appears
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_SYSTEM_NAVIGATION_OBSERVER,
                OnBackInvokedCallback { Log.i(TAG, "observer: the user is leaving") },
            )
        }
        setContent {
            var letter by rememberSaveable { mutableStateOf(false) }
            MaterialTheme {
                Column(Modifier.safeDrawingPadding()) {
                    Button({ letter = true }) { Text("Open the letter") }
                    Button({ start<OldActivity>() }) { Text("Old activity") }
                    Button({ start<OldActivityOptedOut>() }) { Text("Old activity, opted out") }
                }
                if (letter) PeekCard(onClose = { letter = false })
            }
        }
    }

    private inline fun <reified T> start() = startActivity(Intent(this, T::class.java))
}

/** Code from 2015. With target 36 on Android 16, nobody calls these two functions any more. */
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION", "GestureBackNavigation", "MissingSuperCall")
open class OldActivity : ComponentActivity() {
    override fun onBackPressed() {
        Log.i(TAG, "${javaClass.simpleName}.onBackPressed: do you really want to leave?")
        super.onBackPressed()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) Log.i(TAG, "${javaClass.simpleName}.onKeyDown: BACK")
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "${javaClass.simpleName}.onDestroy, isFinishing=$isFinishing")
    }
}

/** The same code, but with android:enableOnBackInvokedCallback="false" in the manifest. */
class OldActivityOptedOut : OldActivity()

private const val TAG = "Back"
