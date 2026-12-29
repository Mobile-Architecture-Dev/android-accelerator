package com.androidaccelerator.p04.ch02

import android.content.res.Configuration
import android.os.Bundle
import android.os.Process
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.io.File

class SurvivalViewModel(handle: SavedStateHandle) : ViewModel() {
    val inViewModel = newMark()
    val inHandle: String = handle["mark"] ?: newMark().also { handle["mark"] = it }
}

/** Puts the same kind of mark in six places. After each change, the log shows which of them are still the old ones. */
class SurvivalScreen : ComponentActivity() {
    private val model: SurvivalViewModel by viewModels()
    private val inField = newMark()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val file = File(filesDir, "mark")
        if (!file.exists()) file.writeText(newMark())
        setContent {
            val remembered = remember { newMark() }
            val saveable = rememberSaveable { newMark() }
            val report = "pid ${Process.myPid()}, field $inField, remember $remembered, ViewModel ${model.inViewModel}, " +
                "rememberSaveable $saveable, SavedStateHandle ${model.inHandle}, disk ${file.readText()}"
            SideEffect { Log.i("Survival", report) }
            Column(Modifier.safeDrawingPadding()) { report.split(", ").forEach { Text(it) } }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.i("Survival", "onConfigurationChanged, no new activity")
    }

    override fun onDestroy() {
        Log.i("Survival", "onDestroy, finishing $isFinishing")
        super.onDestroy()
    }
}

private var marks = 0
/** A mark that shows the process and the order, such as 4711-3. */
internal fun newMark() = "${Process.myPid()}-${++marks}"
