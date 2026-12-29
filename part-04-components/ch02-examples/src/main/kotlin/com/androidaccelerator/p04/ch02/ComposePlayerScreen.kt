package com.androidaccelerator.p04.ch02

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalConfiguration

/** Handles a new size itself. Compose reads the configuration as state, so the layout follows. */
class ComposePlayerScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("Survival", "player: onCreate")
        setContent {
            val size = LocalConfiguration.current
            val layout = if (size.screenWidthDp > size.screenHeightDp) "video beside the comments" else "video above the comments"
            SideEffect { Log.i("Survival", "player: $layout") }
            Text(layout)
        }
    }
}
