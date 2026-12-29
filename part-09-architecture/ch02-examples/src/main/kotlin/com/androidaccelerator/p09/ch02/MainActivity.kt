package com.androidaccelerator.p09.ch02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    val notes: NotesViewModel by viewModels { NotesViewModel.Factory }

    /** What the predecessor has left us. Only for looking: ComponentActivity takes care of it. */
    var inherited: String? = null
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION") val legacy = lastNonConfigurationInstance
        inherited = legacy?.javaClass?.name
        setContent {
            val draft by notes.draft.collectAsState()
            Column(Modifier.padding(32.dp)) {
                Text("Activity ${System.identityHashCode(this@MainActivity)}")
                Text("ViewModel ${System.identityHashCode(notes)}")
                TextField(draft, notes::onDraftChange)
            }
        }
    }
}
