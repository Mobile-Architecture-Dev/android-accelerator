package com.androidaccelerator.p06.ch02.pizza

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/** Connects the state with the pieces. */
@Composable
fun PizzaScreen(onOrder: (total: Int) -> Unit, state: PizzaState = rememberPizzaState()) {
    Column(Modifier.systemBarsPadding()) {
        CountRow(state.count, onChange = state::changeCount)
        Topping.entries.forEach { topping ->
            ToppingRow(topping, checked = topping in state.toppings, onToggle = { state.toggle(topping) })
        }
        Button(onClick = { onOrder(state.total) }, Modifier.testTag("order")) { Text("Order for ${euros(state.total)}") }
    }
}

@Composable
private fun CountRow(count: Int, onChange: (Int) -> Unit) = Row {
    TextButton(onClick = { onChange(-1) }) { Text("Less") }
    Text("$count", Modifier.testTag("count"))
    TextButton(onClick = { onChange(+1) }) { Text("More") }
}

@Composable
private fun ToppingRow(topping: Topping, checked: Boolean, onToggle: () -> Unit) = Row {
    Checkbox(checked, onCheckedChange = { onToggle() }, Modifier.testTag(topping.name))
    Text(topping.name)
}
