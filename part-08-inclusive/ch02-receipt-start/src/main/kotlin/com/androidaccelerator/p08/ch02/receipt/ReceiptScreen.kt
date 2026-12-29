package com.androidaccelerator.p08.ch02.receipt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun ReceiptScreen(order: Order, onLanguage: (String) -> Unit = {}) {
    val text = ReceiptText(LocalResources.current)
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Text(text.title(), Modifier.testTag("words"), style = MaterialTheme.typography.headlineSmall)
        Text(text.thanks(order), Modifier.testTag("words"))
        order.items.forEach { ItemRow(it.name, text.price(it.price, order.currency)) }
        Text(text.total(order), Modifier.testTag("words"), style = MaterialTheme.typography.titleMedium)
        Text(text.ready(order), Modifier.testTag("words"))
        Text(text.call(order), Modifier.testTag("words"))
        Row { listOf("en-US", "pl", "ar", "en-XA").forEach { TextButton(onClick = { onLanguage(it) }) { Text(it) } } }
    }
}

/** The name on the left, the price on the right. */
@Composable
private fun ItemRow(name: String, price: String) {
    Row(Modifier.fillMaxWidth(), Arrangement.Absolute.SpaceBetween) {
        Text(name, Modifier.absolutePadding(left = 24.dp).testTag("name"))
        Text(price, Modifier.testTag("price"))
    }
}
