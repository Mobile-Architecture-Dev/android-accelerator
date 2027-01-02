package com.androidaccelerator.p22.ch04.drills.converter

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun ConverterScreen(state: ConverterState, onAmount: (String) -> Unit, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), Arrangement.spacedBy(8.dp)) {
        val own = state.rows.firstOrNull()
        if (own == null) { Text("Loading rates"); return@Column }
        OutlinedTextField(
            own.amount, onAmount, Modifier.fillMaxWidth(), label = { Text(own.code) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = { if (state.isOld) Text("No connection. These rates may be old") },
        )
        LazyColumn {
            items(state.rows.drop(1), key = { it.code }) { row ->
                ListItem(
                    modifier = Modifier.clickable(onClickLabel = "Calculate from ${row.code}") { onSelect(row.code) },
                    trailingContent = { Text(row.amount) },
                ) { Text(row.code) }
            }
        }
    }
}
