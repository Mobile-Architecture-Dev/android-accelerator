package com.androidaccelerator.p06.ch02

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** Stateless: value in, event out. */
@Composable
fun Stepper(count: Int, onCountChange: (Int) -> Unit) {
    Row {
        TextButton(onClick = { onCountChange(count - 1) }) { Text("−") }
        Text("$count")
        TextButton(onClick = { onCountChange(count + 1) }) { Text("+") }
    }
}

/** Stateful: owns the value, and can say no. */
@Composable
fun TicketPicker(max: Int = 4) {
    var tickets by rememberSaveable { mutableIntStateOf(1) }
    Stepper(tickets, onCountChange = { tickets = it.coerceIn(1, max) })
}
