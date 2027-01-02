package com.androidaccelerator.p22.ch04.drills.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun CartScreen(state: CartState, onAdd: (String) -> Unit, onRemove: (String) -> Unit, onCode: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).safeDrawingPadding().padding(16.dp), Arrangement.spacedBy(8.dp)) { // 👈 in landscape, the total would be gone
        for ((item, count) in state.lines) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                Text("${item.name}, ${item.cents.asMoney()}", Modifier.weight(1f))
                OutlinedButton({ onRemove(item.id) }, Modifier.semantics { contentDescription = "One ${item.name} less" }, enabled = count > 0) { Text("−") }
                Text("$count", Modifier.semantics { contentDescription = "$count in the cart" })
                OutlinedButton({ onAdd(item.id) }, Modifier.semantics { contentDescription = "One more ${item.name}" }) { Text("+") }
            }
        }
        OutlinedTextField(
            state.code, onCode, Modifier.fillMaxWidth(), label = { Text("Coupon") }, singleLine = true,
            isError = state.message != null, supportingText = { state.message?.let { Text(it) } },
        )
        HorizontalDivider()
        Amount("Subtotal", state.bill.subtotal)
        if (state.bill.discount > 0) Amount("Discount", -state.bill.discount)
        Amount("Total", state.bill.total)
    }
}

@Composable
private fun Amount(label: String, cents: Long) = Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, Arrangement.SpaceBetween) {
    Text(label)
    Text(cents.asMoney(), style = MaterialTheme.typography.titleMedium)
}

/** In production, NumberFormat does this, with the user's language and a currency. */
fun Long.asMoney(): String = (if (this < 0) "-" else "") + "%d.%02d".format(kotlin.math.abs(this) / 100, kotlin.math.abs(this) % 100)
