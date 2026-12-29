package com.androidaccelerator.p06.ch02

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun Counters() = Column {
    PlainVariable()
    RememberedCounter()
    RetainedCounter()
    SavedCounter()
}

/** Broken twice: nobody notices the change, and each run starts at 0 again. */
@Composable
fun PlainVariable() {
    var count = 0
    Button(onClick = { count++ }) { Text("plain $count") }
}

@Composable
fun RememberedCounter() {
    var count by remember { mutableIntStateOf(0) }
    Button(onClick = { count++ }) { Text("remember $count") }
}

@Composable
fun RetainedCounter() {
    var count by retain { mutableIntStateOf(0) }
    Button(onClick = { count++ }) { Text("retain $count") }
}

@Composable
fun SavedCounter() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    Button(onClick = { count++ }) { Text("saved $count") }
}
