package com.androidaccelerator.p22.ch05.pocket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PocketScreen(state: PocketState, onQuery: (String) -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(state.query, onQuery, Modifier.fillMaxWidth(), label = { Text("Search") }, singleLine = true)
        when (state.status) {
            Status.LOADING -> Text("Loading")
            Status.FAILED -> { Text("No connection"); Button(onRetry) { Text("Retry") } }
            Status.READY -> {
                Text("Balance ${state.balance}", style = MaterialTheme.typography.titleLarge)
                if (state.rows.isEmpty()) Text("Nothing found")
                LazyColumn {
                    items(state.rows, key = { it.id }) { row ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceBetween) { Text(row.title); Text(row.amount) }
                    }
                }
            }
        }
    }
}
