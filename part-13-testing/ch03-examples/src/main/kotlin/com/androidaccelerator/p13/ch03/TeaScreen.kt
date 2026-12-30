package com.androidaccelerator.p13.ch03

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

fun interface Kettle {
    suspend fun boil()
}

enum class Tea(val text: String) { NONE("No tea yet"), BREWING("Brewing"), READY("Your tea is ready") }

@Composable
fun TeaScreen(kettle: Kettle, reminded: Boolean = false, onRemind: () -> Unit = {}) {
    var tea by remember { mutableStateOf(Tea.NONE) }
    var sugar by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    Column(Modifier.padding(48.dp)) {
        Text(tea.text)
        if (tea == Tea.BREWING) LinearProgressIndicator() // 👈 an animation without an end
        Row {
            Text("Sugar: $sugar")
            IconButton(onClick = { sugar++ }, Modifier.semantics { contentDescription = "More sugar" }) { Text("+") }
        }
        Button(
            enabled = tea != Tea.BREWING,
            onClick = { scope.launch { tea = Tea.BREWING; kettle.boil(); tea = Tea.READY } },
        ) { Text("Brew") }
        Button(onClick = onRemind) { Text(if (reminded) "Reminder is set" else "Remind me") }
        if (tea == Tea.READY) Box(Modifier.size(24.dp).testTag("steam")) // only a picture. It has no words
    }
}
