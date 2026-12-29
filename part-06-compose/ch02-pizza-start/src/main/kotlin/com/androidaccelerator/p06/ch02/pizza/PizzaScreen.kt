package com.androidaccelerator.p06.ch02.pizza

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

// TODO: this screen looks fine, and forgets, miscounts and lies.
@Composable
fun PizzaScreen(onOrder: (total: Int) -> Unit) {
    var count by remember { mutableIntStateOf(1) }
    val toppings by remember { mutableStateOf(mutableSetOf<Topping>()) }
    var total by remember { mutableIntStateOf(BASE_PRICE) }
    LaunchedEffect(count) { total = count * (BASE_PRICE + toppings.sumOf { it.price }) }

    Column(Modifier.systemBarsPadding()) {
        Row {
            TextButton(onClick = { count-- }) { Text("Less") }
            Text("$count", Modifier.testTag("count"))
            TextButton(onClick = { count++ }) { Text("More") }
        }
        Topping.entries.forEach { topping ->
            Row {
                Checkbox(
                    checked = topping in toppings,
                    onCheckedChange = { if (it) toppings.add(topping) else toppings.remove(topping) },
                    modifier = Modifier.testTag(topping.name),
                )
                Text(topping.name)
            }
        }
        Button(onClick = { onOrder(total) }, Modifier.testTag("order")) { Text("Order for ${euros(total)}") }
    }
}
