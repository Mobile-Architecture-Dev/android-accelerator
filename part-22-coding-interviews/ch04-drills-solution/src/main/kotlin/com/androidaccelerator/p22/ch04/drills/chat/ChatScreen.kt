package com.androidaccelerator.p22.ch04.drills.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatScreen(state: ChatState, onDraft: (String) -> Unit, onSend: () -> Unit, onRetry: (String) -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), reverseLayout = true) {
            items(state.messages.asReversed(), key = { it.id }) { Bubble(it, onRetry) }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            OutlinedTextField(state.draft, onDraft, Modifier.weight(1f), label = { Text("Message") })
            Button(onSend, enabled = state.draft.isNotBlank()) { Text("Send") }
        }
    }
}

@Composable
private fun Bubble(message: Message, onRetry: (String) -> Unit) {
    val failed = message.status == Status.FAILED
    Column(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .then(if (failed) Modifier.clickable(onClickLabel = "Send again") { onRetry(message.id) } else Modifier)
            .padding(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(message.text)
        Text( // 👈 a word, and not only a color
            when (message.status) { Status.PENDING -> "Sending…"; Status.SENT -> "Sent"; Status.FAILED -> "Not sent. Tap to try again" },
            color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
