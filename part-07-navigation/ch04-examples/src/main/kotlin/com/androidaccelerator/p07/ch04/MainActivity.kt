package com.androidaccelerator.p07.ch04

import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { Box(Modifier.safeDrawingPadding()) { RecipeApp() } } }
    }

    /** What the system shows for Meta + / */
    override fun onProvideKeyboardShortcuts(
        data: MutableList<KeyboardShortcutGroup>, menu: Menu?, deviceId: Int,
    ) {
        data += KeyboardShortcutGroup(
            "Cooking",
            listOf(KeyboardShortcutInfo("Next step", KeyEvent.KEYCODE_DPAD_RIGHT, 0)),
        )
    }
}
