package com.androidaccelerator.p06.ch11.cart

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay

@Stable
class CartState(count: Int = 1) {
    var count by mutableIntStateOf(count)
    var undo by mutableStateOf(false)
    var ordered by mutableStateOf(false)
}

typealias Cart = @Composable (CartState) -> Unit

/**
 * More and Less change the count. Less stops at 0, and an empty cart can't be ordered.
 * After Less, there's an Undo button for 3 seconds.
 */
@Composable
fun GoodCart(state: CartState) = CartScreen(state)

@Composable
internal fun CartScreen(state: CartState, min: Int = 0, checkEmpty: Boolean = true, undoMs: Long = 3_000, label: String = "Less") {
    LaunchedEffect(state.undo) { if (state.undo) { delay(undoMs); state.undo = false } }
    Column(Modifier.systemBarsPadding()) {
        Row {
            TextButton({ if (state.count > min) { state.count--; state.undo = true } }, Modifier.semantics { contentDescription = label }) { Text("−") }
            Text("${state.count} pizzas")
            TextButton({ state.count++ }, Modifier.semantics { contentDescription = "More" }) { Text("+") }
        }
        if (state.undo) TextButton({ state.count++; state.undo = false }) { Text("Undo") }
        Button({ state.ordered = true }, enabled = !checkEmpty || state.count > 0) { Text("Order") }
        if (state.ordered) Text("Thank you")
    }
}
