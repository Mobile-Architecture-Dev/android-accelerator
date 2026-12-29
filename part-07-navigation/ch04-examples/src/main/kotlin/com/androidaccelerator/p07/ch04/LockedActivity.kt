package com.androidaccelerator.p07.ch04

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo

/**
 * "portrait" in the manifest. On a phone, that's still true. On a display from sw600dp on, with target 37,
 * nobody listens any more. Try it with an emulator:
 *
 * adb shell wm size 2560x1600 && adb shell wm density 320
 */
class LockedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val size = LocalWindowInfo.current.containerDpSize
            Text("My window: ${size.width} x ${size.height}", Modifier.safeDrawingPadding())
        }
    }
}
