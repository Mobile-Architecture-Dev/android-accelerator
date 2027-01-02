package com.androidaccelerator.p19.ch02.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** One screen for both platforms. What happens after a tap is the business of the host. */
@Composable
fun MenuCard(dish: String, price: String, onOrder: (Int) -> Unit, modifier: Modifier = Modifier) {
    var count by remember { mutableStateOf(1) }
    Card(modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            Text("$count x $dish", style = MaterialTheme.typography.headlineSmall)
            Text(price, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { count++; onOrder(count) }) { Text("One more") }
        }
    }
}
