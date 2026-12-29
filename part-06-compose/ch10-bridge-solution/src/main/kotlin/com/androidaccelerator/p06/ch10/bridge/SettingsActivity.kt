package com.androidaccelerator.p06.ch10.bridge

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/** An old screen: a title as a view, and a new part in Compose below it. */
class SettingsActivity : ComponentActivity() {
    var volume by mutableIntStateOf(30)
    val calls = mutableListOf<Int>()
    lateinit var panel: SoundPanel
    lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        panel = SoundPanel(this).apply {
            bind { SoundSettings(volume, onVolume = { calls += it; volume = it }) }
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(TextView(context).apply { text = "Settings" })
            addView(panel)
        }
        setContentView(root)
    }
}
